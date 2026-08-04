(ns untiljapan.slides.hero
  (:require [untiljapan.components.atoms :as atoms]))

(def slide-layers
  {:layout      "relative w-full h-screen flex flex-col items-center justify-center overflow-hidden"
   :aesthetic   "bg-base text-content"
   :interactive ""})

(defn slide-hero []
  [:section {:data-slide "hero"
             :class (atoms/cx (:layout slide-layers) (:aesthetic slide-layers) (:interactive slide-layers))}
   [:div {:class (atoms/cx "absolute inset-0 w-full h-[120%] -top-[10%] bg-center bg-cover will-change-transform")
          :style {:background-image "url('https://www.untiljapan.xyz/wp-content/uploads/sites/2789/2025/09/artwork-440x440-1-compressed.jpg')"
                  :filter "grayscale(100%) contrast(120%)"
                  :transform "translateY(calc(var(--scroll-y, 0px) * 0.35))"}}]
   [:div {:class (atoms/cx "absolute inset-0 bg-gradient-to-t from-base via-base/30 to-base/70")}]
    [:div {:class (atoms/cx "absolute right-8 md:right-16 top-1/2 -translate-y-1/2 text-content/30 font-serif text-4xl md:text-6xl [writing-mode:vertical-rl] tracking-[0.4em] select-none opacity-0 transition-all duration-1000 ease-out [.slide-in-view_&]:opacity-100 delay-500")}
     "静かな旅"]
    [:div {:class (atoms/cx "relative z-10 text-center px-6 flex flex-col items-center")
           :style {:transform "translateY(calc(var(--scroll-y, 0px) * -0.2))"}}
     [:h1 {:class (atoms/cx "font-serif text-7xl md:text-[12rem] tracking-tighter uppercase text-content leading-none opacity-0 translate-y-8 transition-all duration-[1200ms] ease-out [.slide-in-view_&]:opacity-100 [.slide-in-view_&]:translate-y-0 delay-300")} "UntilJapan"]
     [:div {:class (atoms/cx "mt-8 h-px w-24 md:w-40 bg-brand mx-auto opacity-0 scale-x-0 origin-center transition-all duration-[1000ms] ease-out [.slide-in-view_&]:opacity-100 [.slide-in-view_&]:scale-x-100 delay-700")}]
     [:div {:class (atoms/cx "mt-8 text-[9px] font-mono text-content/40 text-left max-w-xs leading-relaxed border-t border-content/10 pt-4 uppercase tracking-[0.2em] opacity-0 translate-y-8 transition-all duration-[1200ms] ease-out [.slide-in-view_&]:opacity-100 [.slide-in-view_&]:translate-y-0 delay-900")}
      "until·ja·pan  / ʌnˈtɪl dʒəˈpæn /" [:br]
      "[prep + n.] 1. state of anticipating rising sun" [:br]
      "origin: UJ-SYS-09 // Tokyo [35.6762°N 139.6503°E]" [:br]
      "system: active recursive loop"]]
   [:div {:class (atoms/cx "absolute bottom-8 left-1/2 -translate-x-1/2 flex items-center gap-3 text-content/50 text-[10px] tracking-[0.4em] uppercase z-10")}
    [:span {:class (atoms/cx "text-brand animate-pulse text-lg")} "→"]]])
