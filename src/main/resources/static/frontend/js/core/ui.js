const say = (t, k) => {
  S.msg = [t, k || ""];
};
function renderAlert() {
  document.querySelectorAll("[data-alert]").forEach((e) => {
    e.hidden = !S.msg;
    if (S.msg) {
      e.className = "al " + S.msg[1];
      e.querySelector("[data-alert-text]").textContent = S.msg[0];
    }
  });
}

let _shown = null;
function renderModal() {
  const m = $("#modal");
  if (!m || S.m === _shown) return;
  _shown = S.m;
  if (S.m) {
    $("#modal-title").textContent = S.m.t;
    $("#modal-body").innerHTML = S.m.b;
    $("#modal-ok").className = S.m.c || "";
    m.hidden = false;
  } else {
    m.hidden = true;
    $("#modal-body").innerHTML = "";
  }
}
const M = (t, b, ok, c) => {
    S.m = { t, b, ok, c };
    renderModal();
  },
  cl = () => {
    S.m = null;
    renderModal();
  };
on("click", "#modal-ok", () => S.m.ok());
on("click", "#modal-cancel", () => {
  S.m = null;
  R();
});

function R() {
  if (REDIRECTING) return;
  save();
  renderAlert();
  renderModal();
  if (typeof renderPage == "function") renderPage();
  if (typeof renderLayout == "function") renderLayout();
}

function redirect(v) {
  S.v = v;
  REDIRECTING = true;
  save();
  location.href = ROOT + PAGES[v];
}
const forget = () => {
  S.role = null;
  S.me = null;
  S.did = null;
  S.name = "";
  S.un = "";
  S.docName = "";
};
function out() {
  setToken(null);
  forget();
  S.v = "home";
  S.msg = null;
  redirect("home");
}
on("click", "[data-close-alert]", () => {
  S.msg = null;
  R();
});
on("click", "[data-go]", () => {
  S.msg = null;
  save();
});
on("click", "[data-nav]", (t) => {
  S.msg = null;
  S.m = null;
  S.tab = "a";
  if (t.hasAttribute("data-reset-slot")) S.slot = null;
  save();
});
on("click", "[data-logout]", (t, e) => {
  setToken(null);
  if (t.tagName == "A") {
    forget();
    S.v = "home";
    S.msg = null;
    save();
  } else {
    e.preventDefault();
    out();
  }
});
