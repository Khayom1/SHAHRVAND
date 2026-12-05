import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { randomBytes } from "node:crypto";

const gradle = readFileSync("app/build.gradle.kts", "utf8");
const base = gradle.match(/https:\/\/[a-z0-9]+\.supabase\.co/)?.[0];
const key = gradle.match(/sb_publishable_[A-Za-z0-9_-]+/)?.[0];
assert(base && key, "Missing public backend config");

async function call(path, { method = "POST", body, token, prefer } = {}) {
  const response = await fetch(base + path, {
    method,
    headers: {
      apikey: key,
      ...(body !== undefined ? { "Content-Type": "application/json" } : {}),
      ...(token ? { Authorization: "Bearer " + token } : {}),
      ...(prefer ? { Prefer: prefer } : {}),
    },
    body: body === undefined ? undefined : JSON.stringify(body),
    signal: AbortSignal.timeout(20_000),
  });
  const text = await response.text();
  return { status: response.status, data: text ? JSON.parse(text) : null };
}

const auth = (body, token) => call("/functions/v1/shahrvand-auth", { body, token });
const quiz = (action, body, token) => call("/rest/v1/rpc/shahrvand_" + action, { body, token });
const notes = "/rest/v1/shahrvand_notes";
const finance = "/rest/v1/shahrvand_financial_entries";
const accounts = [];

function password() {
  return randomBytes(20).toString("hex");
}

function status(result, expected, description) {
  assert.equal(result.status, expected, description + " " + (result.data?.error || result.data?.code || ""));
}

async function signIn(account) {
  const result = await auth({ action: "login", login: account.login, password: account.password });
  status(result, 200, "Sign in");
  assert(result.data.session?.access_token, "Missing login session");
  return result.data.session;
}

async function register() {
  const account = { login: "ci_" + randomBytes(8).toString("hex"), password: password() };
  const result = await auth({ action: "register", first_name: "CI", age: 18, ...account });
  status(result, 201, "Register adult");
  accounts.push(account);
  account.session = result.data.session ?? await signIn(account);
  account.id = result.data.profile?.id ?? account.session.user.id;
  assert(account.session.access_token && account.id, "Missing registered account identity");
  return account;
}

async function deleteAccount(account) {
  const remove = () => auth({ action: "delete_account", current_password: account.password }, account.session?.access_token);
  let deleted = await remove();
  if (deleted.status === 401) {
    account.session = await signIn(account);
    deleted = await remove();
  }
  status(deleted, 200, "Delete synthetic account");
  assert(deleted.data.ok, "Missing account deletion confirmation");
  account.deleted = true;
}

try {
  const underage = await auth({ action: "register", first_name: "CI", age: 17, login: "ci_" + randomBytes(8).toString("hex"), password: password() });
  status(underage, 400, "Reject underage online account");
  assert.equal(underage.data.error, "INVALID_AGE");

  const first = await register();
  const second = await register();
  let token = first.session.access_token;
  const foreignToken = second.session.access_token;

  const note = await call(notes, { token, prefer: "return=representation", body: { user_id: first.id, kind: "note", title: "CI", body: "Synthetic" } });
  status(note, 201, "Create own note");
  const notePath = notes + "?id=eq." + note.data[0].id;
  const ownNote = await call(notePath, { method: "GET", token });
  status(ownNote, 200, "Read own note");
  assert.equal(ownNote.data.length, 1);
  const otherNote = await call(notePath, { method: "GET", token: foreignToken });
  status(otherNote, 200, "Read notes through second account");
  assert.deepEqual(otherNote.data, [], "Cross-account note was visible");

  const record = await call(finance, { token, prefer: "return=representation",
    body: { user_id: first.id, entry_type: "expense", category: "groceries", currency: "TJS", amount: "123456789.01" } });
  status(record, 201, "Create exact-decimal finance record");
  assert.equal(String(record.data[0].amount), "123456789.01");
  const foreignFinance = await call(finance + "?id=eq." + record.data[0].id, { method: "GET", token: foreignToken });
  status(foreignFinance, 200, "Read finance records through second account");
  assert.deepEqual(foreignFinance.data, [], "Cross-account finance record was visible");

  const question = await quiz("get_daily_quiz", {}, token);
  status(question, 200, "Load quiz");
  assert(question.data.id && !question.data.answered && question.data.explanation === null, "Quiz missing or exposed its explanation before submission");
  const answered = await quiz("submit_daily_quiz", { p_task_id: question.data.id, p_option: 0 }, token);
  status(answered, 200, "Submit quiz");
  assert(answered.data.answered && answered.data.explanation, "Answered quiz is missing its explanation");
  const repeated = await quiz("submit_daily_quiz", { p_task_id: question.data.id, p_option: 1 }, token);
  status(repeated, 200, "Repeat quiz submission");
  assert(repeated.data.selected === 0 && repeated.data.xp === answered.data.xp, "Repeated submission changed result");

  const localSession = await signIn(first);
  const refreshed = await call("/auth/v1/token?grant_type=refresh_token", { body: { refresh_token: localSession.refresh_token } });
  status(refreshed, 200, "Refresh session");
  assert(refreshed.data?.refresh_token && refreshed.data.access_token, "Refresh returned no credentials");
  const logout = await call("/auth/v1/logout?scope=local", { token: refreshed.data.access_token });
  status(logout, 204, "Revoke current session");
  const afterLogout = await call(notePath, { method: "GET", token: refreshed.data.access_token });
  assert(afterLogout.status === 401 || (afterLogout.status === 200 && afterLogout.data.length === 0), "Revoked session can still read notes");
  status(await quiz("get_daily_quiz", {}, token), 200, "Independent session survives local sign-out");

  const priorSession = await signIn(first);
  const changedPassword = password();
  const changed = await auth({ action: "change_password", current_password: first.password, new_password: changedPassword }, token);
  status(changed, 200, "Change password");
  first.password = changedPassword;
  assert.equal(changed.data.sessions_revoked, true, "Other sessions were not revoked after password change");
  const oldSessionAfterChange = await call(notePath, { method: "GET", token: priorSession.access_token });
  assert(oldSessionAfterChange.status === 401 || (oldSessionAfterChange.status === 200 && oldSessionAfterChange.data.length === 0), "Old session can still read notes after password change");
  const initiatingSession = await call(notePath, { method: "GET", token });
  assert(initiatingSession.status === 401 || (initiatingSession.status === 200 && initiatingSession.data.length === 0), "Initiating session can still read notes after password change");
  first.session = await signIn(first);
  token = first.session.access_token;

  const recovery = await auth({ action: "create_recovery", current_password: first.password }, token);
  status(recovery, 200, "Generate recovery code");
  assert.match(recovery.data.recovery_code, /^[0-9a-f]{48}$/);
  const newPassword = password();
  const payload = { action: "recover_account", login: first.login, recovery_code: recovery.data.recovery_code, password: newPassword };
  status(await auth(payload), 200, "Recover account");
  first.password = newPassword;
  const afterRecovery = await call(notePath, { method: "GET", token });
  assert(afterRecovery.status === 401 || (afterRecovery.status === 200 && afterRecovery.data.length === 0), "Prior session can still read notes after recovery");
  first.session = await signIn(first);
  status(await auth(payload), 401, "Reject reused recovery code");
  await deleteAccount(first);
  status(await auth({ action: "login", login: first.login, password: first.password }), 401, "Reject login after deletion");
  await deleteAccount(second);
  console.log("Backend checks passed: adult registration, quiz, finance precision, cross-account isolation, refresh, local sign-out, password change, recovery and deletion.");
} finally {
  for (const account of accounts.filter((item) => !item.deleted)) {
    try {
      await deleteAccount(account);
    } catch {
      console.error("Failed to clean up synthetic account:", account.login);
      process.exitCode = 1;
    }
  }
}
