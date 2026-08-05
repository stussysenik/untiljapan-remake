(ns untiljapan.slides.hero
  (:require [re-frame.core :as rf]
            [untiljapan.components.atoms :as atoms]))

;; Slide I — the masthead. Read, never scrolled: backdrop plate below,
;; editorial grid above. Both defined, neither overlaps.

(def slide-layers
  {:layout      "relative w-full h-full overflow-hidden"
   :aesthetic   "bg-base text-content"
   :interactive ""})

(defn slide-hero []
  (let [grade (rf/subscribe [:color-mode])
        remix? (rf/subscribe [:remix?])]
    (fn []
      [:section {:data-slide "hero"
                 :data-cursor "card"
                 :class (atoms/cx (:layout slide-layers) (:aesthetic slide-layers) (:interactive slide-layers))}
       ;; layer I — backdrop plate (fixed geometry; the frame never scrolls)
       [:div {:class (atoms/cx "absolute inset-0 bg-center bg-cover")
              :style {:background-image "url('https://www.untiljapan.xyz/wp-content/uploads/sites/2789/2025/09/artwork-440x440-1-compressed.jpg')"
                      :filter "grayscale(100%) contrast(120%)"}}]
       [:div {:class (atoms/cx "absolute inset-0 bg-gradient-to-t from-base via-base/30 to-base/60")}]
       (when (= @grade :chroma)
         [:div {:class "absolute inset-0 chroma-wash"}])

       ;; layer II — editorial grid (12 columns, 2rem gutters, edge margins)
       ;; padded vertically to prevent overlap with top navbar and bottom console
       [:div {:class (atoms/cx (str "relative z-10 h-full w-full grid grid-cols-12 gap-x-3 md:gap-x-8 pt-24 pb-20 md:pt-32 md:pb-24 " (:edge atoms/grid)))}

        ;; left column — the word
        [:div {:class (atoms/cx "col-span-12 md:col-span-7 flex flex-col justify-center")}
         [:h1 {:class (atoms/cx "font-serif text-4xl sm:text-5xl md:text-6xl xl:text-7xl tracking-tighter uppercase text-content leading-none opacity-0 translate-y-8 transition-all duration-[1200ms] ease-out [.slide-in-view_&]:opacity-100 [.slide-in-view_&]:translate-y-0 delay-300")}
          (if @remix? "UntilJapan" "untiljapan")]
         [:div {:class (atoms/cx "mt-10 h-px w-24 bg-brand opacity-0 scale-x-0 origin-left transition-all duration-[1000ms] ease-out [.slide-in-view_&]:opacity-100 [.slide-in-view_&]:scale-x-100 delay-700")}]]

        ;; right column — the place
        [:div {:class (atoms/cx "col-span-5 hidden md:flex flex-col items-end justify-center gap-20")}
         [:div {:class (atoms/cx "text-content/30 font-serif text-4xl md:text-6xl [writing-mode:vertical-rl] tracking-[0.4em] select-none opacity-0 transition-all duration-1000 ease-out [.slide-in-view_&]:opacity-100 delay-500")}
          (if @remix? "静かな旅" "OFFICIAL SITE")]
         [:div {:class (atoms/cx "text-[9px] font-mono text-content/40 text-right uppercase tracking-[0.2em] leading-relaxed border-t border-content/10 pt-4 opacity-0 transition-all duration-1000 ease-out [.slide-in-view_&]:opacity-100 delay-1100")}
          (if @remix?
            "origin: TOKYO EDGE — 東京都 ◉"
            "distribution: INTERSCOPE · UMG ◉")]]]])))
