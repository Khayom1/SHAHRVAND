"use strict";

const base = "https://midxfxdrzxmlwuphdpeq.supabase.co";
const publishableKey = "sb_publishable_fnHMOIE2ts4h22lLHMwiHg_9g-mAVVh";
const text = {
  tg: {
    heading: "Нест кардани ҳисоби ШАҲРВАНД",
    description: "Профил, ёддоштҳо, сабтҳои молиявӣ ва ҷавобҳои шумо аз сервер пок мешаванд. Ин амалро баргардондан мумкин нест.",
    local: "Ин саҳифа рӯйхатҳои офлайни дастгоҳро пок намекунад. Барои тоза кардани онҳо маълумоти барномаро дар танзимоти Android пок кунед.",
    "login-label": "Логин", "password-label": "Пароли ҷорӣ",
    "confirm-label": "Ман мехоҳам ҳисоби худро пурра нест кунам.",
    delete: "Ҳисобро нест кардан", privacy: "Сиёсати махфият",
    busy: "Дархост иҷро мешавад…", done: "Ҳисоб ва маълумоти серверии шумо пок шуданд.",
    invalid: "Логин ва паролро санҷед.", limited: "Кӯшишҳо зиёд шуданд. Баъдтар такрор кунед.",
    failed: "Сервер ҳазфи ҳисобро тасдиқ накард. Пайвастшавиро санҷед ва дубора кӯшиш кунед."
  },
  ru: {
    heading: "Удаление аккаунта SHAHRVAND",
    description: "Ваш профиль, заметки, финансовые записи и ответы будут удалены с сервера. Это действие необратимо.",
    local: "Эта страница не очищает офлайн-списки на устройстве. Чтобы удалить их, очистите данные приложения в настройках Android.",
    "login-label": "Логин", "password-label": "Текущий пароль",
    "confirm-label": "Я хочу окончательно удалить свой аккаунт.",
    delete: "Удалить аккаунт", privacy: "Политика конфиденциальности",
    busy: "Выполняем запрос…", done: "Аккаунт и данные на сервере удалены.",
    invalid: "Проверьте логин и пароль.", limited: "Слишком много попыток. Повторите позже.",
    failed: "Сервер не подтвердил удаление. Проверьте соединение и повторите попытку."
  },
  en: {
    heading: "Delete your SHAHRVAND account",
    description: "Your profile, notes, financial records and answers will be deleted from the server. This cannot be undone.",
    local: "This page cannot clear offline lists from your device. To remove them, clear the app's data in Android settings.",
    "login-label": "Username", "password-label": "Current password",
    "confirm-label": "I want to permanently delete my account.",
    delete: "Delete account", privacy: "Privacy policy",
    busy: "Processing the request…", done: "Your account and server data were deleted.",
    invalid: "Check your username and password.", limited: "Too many attempts. Try again later.",
    failed: "The server did not confirm deletion. Check your connection and try again."
  }
};

const element = (id) => document.getElementById(id);
const form = element("deletion-form");
const language = element("language");
const fields = ["login", "password", "confirm", "delete"];
const labels = ["heading", "description", "local", "login-label", "password-label", "confirm-label", "delete", "privacy"];
let status = "";
let busy = false;
let deleted = false;

function render() {
  const selected = Object.hasOwn(text, language.value) ? language.value : "tg";
  const copy = text[selected];
  document.documentElement.lang = selected;
  document.title = copy.heading;
  for (const label of labels) element(label).textContent = copy[label];
  element("status").textContent = copy[status] ?? "";
  for (const field of fields) element(field).disabled = busy || deleted;
}

async function request(path, { body, token }) {
  return fetch(base + path, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      "apikey": publishableKey,
      ...(token ? { Authorization: "Bearer " + token } : {})
    },
    credentials: "omit",
    redirect: "error",
    cache: "no-store",
    body: JSON.stringify(body),
    signal: AbortSignal.timeout(20_000)
  });
}

if (window.top === window.self) {
  language.addEventListener("change", render);
  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    if (busy || deleted || !form.reportValidity()) return;
    const login = element("login").value.trim();
    const password = element("password").value;
    let token;
    busy = true;
    status = "busy";
    render();
    try {
      const signIn = await request("/functions/v1/shahrvand-auth", { body: { action: "login", login, password } });
      const result = await signIn.json();
      token = result.session?.access_token;
      if (!signIn.ok || !token) {
        status = signIn.status === 429 ? "limited" : signIn.status === 401 ? "invalid" : "failed";
        return;
      }

      const removal = await request("/functions/v1/shahrvand-auth", {
        token, body: { action: "delete_account", current_password: password }
      });
      const confirmation = await removal.json();
      deleted = removal.ok && confirmation.ok === true;
      if (deleted) form.reset();
      status = deleted ? "done" : "failed";
    } catch {
      status = "failed";
    } finally {
      element("password").value = "";
      if (!deleted && token) {
        await request("/auth/v1/logout?scope=local", { token }).catch(() => {});
      }
      busy = false;
      render();
    }
  });
  render();
}
