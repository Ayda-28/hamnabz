let REDIRECTING = false;
(function guard() {
  if (S.role && !getToken()) {
    S.role = null;
    S.me = null;
    S.name = "";
    S.un = "";
    S.docName = "";
  }
  S.v = PAGE;
  if (S.role) {
    if (PAGE != "home" && (PUB.includes(PAGE) || !OKV[S.role].includes(PAGE)))
      S.v = HOME_PAGE_BY_ROLE_CODE[S.role];
  } else if (!PUB.includes(PAGE)) S.v = "login";

  if (S.v == "dst" && !getToken()) S.v = "login";
  if (S.v == "pk" && !S.doc) S.v = "ps";
  if (S.v == "dt" && !S.pt) S.v = "da";
  if (S.v != PAGE) {
    REDIRECTING = true;
    document.documentElement.style.visibility = "hidden";
    save();
    location.replace(ROOT + PAGES[S.v]);
  }
})();
