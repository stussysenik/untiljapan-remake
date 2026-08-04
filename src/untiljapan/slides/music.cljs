(ns untiljapan.slides.music
  (:require [untiljapan.components.atoms :as atoms]
            [untiljapan.components.molecules :as mol]))

(def slide-layers
  {:layout      "relative w-full min-h-screen flex flex-col items-center justify-center overflow-hidden py-24 md:py-32"
   :aesthetic   "bg-base text-content"
   :interactive ""})

(defn slide-music []
  [:section {:data-slide "music"
             :class (atoms/cx (:layout slide-layers) (:aesthetic slide-layers) (:interactive slide-layers))}
   [:div {:class (atoms/cx "w-full max-w-6xl px-8 md:px-12 relative z-10")
          :style {:transform "translateY(calc(var(--scroll-y, 0px) * -0.05))"}}
    [:div {:class (atoms/cx "flex items-end justify-between mb-10 md:mb-14")}
     [:h2 {:class (atoms/cx "font-serif text-4xl md:text-6xl tracking-widest uppercase opacity-0 translate-y-8 transition-all duration-[1000ms] ease-out [.slide-in-view_&]:opacity-100 [.slide-in-view_&]:translate-y-0 delay-100")} "01 / UJ-CATALOG"]
     [:p {:class (atoms/cx "hidden md:block font-mono text-[9px] tracking-[0.25em] text-content/40 opacity-0 transition-all duration-1000 ease-out [.slide-in-view_&]:opacity-100 delay-300")} "[UJ-DISC-DECK v2.6]"]]
    [:div {:class (atoms/cx "grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-8 md:gap-12")}
     (doall
      (map-indexed
       (fn [i {:keys [id] :as album}]
         ^{:key id}
         [:div {:class (atoms/cx "opacity-0 translate-y-12 transition-all duration-[1000ms] ease-out [.slide-in-view_&]:opacity-100 [.slide-in-view_&]:translate-y-0")
                :style {:transition-delay (str (+ 300 (* i 150)) "ms")}}
          [mol/album-card {:album album}]])
       mol/albums))]]
   [:div {:class (atoms/cx "absolute bottom-12 right-12 md:bottom-16 md:right-20 font-mono text-[8px] tracking-[0.25em] text-content/25 text-right leading-normal uppercase select-none opacity-0 transition-all duration-1000 ease-out [.slide-in-view_&]:opacity-100 delay-900")}
    "CYBERNETIC FEEDBACK SYSTEM //" [:br]
    "input -> compiler -> ast -> ir -> audio-reactivity" [:br]
    "gain coefficient: 1.618 // tracking lock: active" [:br]
    "∮[x] = ∫ f(t) dt // recursive loop: stabilized"]])
