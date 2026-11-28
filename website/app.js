// Interactive SixQs Card Deck & Key Term Dialog
(() => {
  const deck = document.querySelector("[data-q-deck]");
  if (!deck) return;

  const slides = Array.from(deck.querySelectorAll("[data-q-slide]"));
  const dots = Array.from(deck.querySelectorAll("[data-q-dot]"));
  const prevBtn = deck.querySelector("[data-q-prev]");
  const nextBtn = deck.querySelector("[data-q-next]");
  const tabButtons = Array.from(deck.querySelectorAll("[data-q-tab]"));

  let activeIndex = 0;

  function setActive(index) {
    activeIndex = (index + slides.length) % slides.length;

    slides.forEach((slide, i) => {
      const isCurrent = i === activeIndex;
      slide.hidden = !isCurrent;
      slide.setAttribute("aria-hidden", String(!isCurrent));
    });

    dots.forEach((dot, i) => {
      const isCurrent = i === activeIndex;
      dot.setAttribute("aria-selected", String(isCurrent));
      dot.classList.toggle("is-active", isCurrent);
    });

    tabButtons.forEach((btn, i) => {
      const isCurrent = i === activeIndex;
      btn.setAttribute("aria-selected", String(isCurrent));
    });
  }

  prevBtn?.addEventListener("click", () => setActive(activeIndex - 1));
  nextBtn?.addEventListener("click", () => setActive(activeIndex + 1));

  dots.forEach((dot, i) => {
    dot.addEventListener("click", () => setActive(i));
  });

  tabButtons.forEach((btn, i) => {
    btn.addEventListener("click", () => setActive(i));
  });

  // Key Term Modal (<dialog>)
  const dialog = document.getElementById("term-dialog");
  const dialogTitle = document.getElementById("term-dialog-title");
  const dialogBody = document.getElementById("term-dialog-body");
  const dialogClose = dialog?.querySelector("[data-dialog-close]");

  document.querySelectorAll("[data-term-title]").forEach((chip) => {
    chip.addEventListener("click", () => {
      if (!dialog || !dialogTitle || !dialogBody) return;
      dialogTitle.textContent = chip.getAttribute("data-term-title") || "";
      dialogBody.textContent = chip.getAttribute("data-term-def") || "";
      dialog.showModal();
    });
  });

  dialogClose?.addEventListener("click", () => dialog?.close());

  dialog?.addEventListener("click", (event) => {
    if (event.target === dialog) {
      dialog.close();
    }
  });

  setActive(0);

  // Scroll-reveal animations (respecting reduced motion)
  const revealTargets = Array.from(document.querySelectorAll("[data-reveal]"));
  const prefersReducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
  if (revealTargets.length > 0 && !prefersReducedMotion && "IntersectionObserver" in window) {
    document.documentElement.classList.add("reveal-ready");
    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add("is-visible");
            observer.unobserve(entry.target);
          }
        });
      },
      { threshold: 0.14 }
    );
    revealTargets.forEach((el) => observer.observe(el));
  }
})();
