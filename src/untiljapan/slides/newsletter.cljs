(ns untiljapan.slides.newsletter
  (:require [re-frame.core :as rf]
            [untiljapan.components.atoms :as atoms]
            [untiljapan.components.molecules :as mol]))

;; Slide III — the transmission. Editorial split: plate left (5 cols),
;; form right (6 cols, offset). No floats, no blobs, no overlap.

(def slide-layers
  {:layout      "relative w-full h-full overflow-hidden"
   :aesthetic   "bg-base text-content"
   :interactive ""})

(defn slide-newsletter []
  (let [remix? (rf/subscribe [:remix?])]
    (fn []
      [:section {:data-slide "newsletter"
                 :class (atoms/cx (:layout slide-layers) (:aesthetic slide-layers) (:interactive slide-layers))}
       [:div {:class (atoms/cx (str "relative z-10 w-full h-full grid grid-cols-12 gap-x-3 md:gap-x-8 items-center pt-24 pb-20 md:pt-32 md:pb-24 " (:edge atoms/grid)))}
        
        ;; left — plate
        [:div {:class (atoms/cx "col-span-12 md:col-span-5 flex justify-center opacity-0 -translate-x-12 transition-all duration-[1200ms] ease-out [.slide-in-view_&]:opacity-100 [.slide-in-view_&]:translate-y-0 delay-200")}
         [:div {:class "relative border border-content/12 bg-base p-2 shadow-2xl group overflow-hidden w-full max-w-md"}
          [:div {:class "absolute inset-0 bg-brand/10 opacity-0 group-hover:opacity-100 transition-opacity duration-500 pointer-events-none z-10"}]
          [:img {:src "/starting-soon.png"
                 :alt "About to Start"
                 :class "w-full aspect-[2/1] object-cover filter grayscale contrast-125 saturate-0 transition-transform duration-700 group-hover:scale-[1.03]"}]
          [:div {:class "mt-2 flex justify-between font-mono text-[8px] tracking-[0.2em] text-content/40 uppercase px-1"}
           [:span "DECAY MODEL · STARTING SOON"]
           [:span "TASTE-◉"]]]]
        
        ;; right — form
        [:div {:class (atoms/cx "col-span-12 md:col-span-6 md:col-start-7 text-center md:text-left flex flex-col justify-center")}
         [:h2 {:class (atoms/cx "font-serif text-2xl sm:text-4xl md:text-5xl mb-8 tracking-widest uppercase text-content opacity-0 translate-y-8 transition-all duration-[1000ms] ease-out [.slide-in-view_&]:opacity-100 [.slide-in-view_&]:translate-y-0 delay-300")} 
          (if @remix? "II / UJ-TRANSMISSION" "II / UJ-NEWSLETTER")]
         [:div {:class (atoms/cx "opacity-0 translate-y-8 transition-all duration-[1000ms] ease-out [.slide-in-view_&]:opacity-100 [.slide-in-view_&]:translate-y-0 delay-500")}
          [mol/newsletter-form]]
         [:div {:class (atoms/cx "opacity-0 translate-y-8 transition-all duration-[1000ms] ease-out [.slide-in-view_&]:opacity-100 [.slide-in-view_&]:translate-y-0 delay-700")}
          (if @remix?
            [:div {:class "text-[9px] font-mono text-content/35 max-w-xs mx-auto md:mx-0 mt-12 leading-relaxed border-t border-content/10 pt-6 uppercase tracking-[0.15em] text-left"}
             "TOKYO ◉ — 35.6812° N · 139.7671° E"]
            [:div {:class "mt-12 border-t border-content/10 pt-6 text-left"}
             [:div {:class "text-[9px] font-mono text-content/35 uppercase tracking-[0.15em] mb-3.5"}
              "connect / social"]
             [:div {:class "flex flex-wrap gap-4 text-[10px] font-mono tracking-[0.15em]"}
              [:a {:href "https://www.instagram.com/untiljapan/" :target "_blank" :class "text-content/60 hover:text-brand transition-colors duration-300"} "Instagram"]
              [:a {:href "https://x.com/fujidreams" :target "_blank" :class "text-content/60 hover:text-brand transition-colors duration-300"} "X.com"]
              [:a {:href "https://soundcloud.com/untiljapan" :target "_blank" :class "text-content/60 hover:text-brand transition-colors duration-300"} "Soundcloud"]
              [:a {:href "https://discord.com/invite/PunBNcaRq7" :target "_blank" :class "text-content/60 hover:text-brand transition-colors duration-300"} "Discord"]]])]]]])))
