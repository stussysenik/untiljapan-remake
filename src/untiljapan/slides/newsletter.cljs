(ns untiljapan.slides.newsletter
  (:require [untiljapan.components.atoms :as atoms]
            [untiljapan.components.molecules :as mol]))

(def slide-layers
  {:layout      "relative w-full min-h-screen flex flex-col items-center justify-center overflow-hidden py-24 md:py-32"
   :aesthetic   "bg-base text-content"
   :interactive ""})

(defn slide-newsletter []
  [:section {:data-slide "newsletter"
             :class (atoms/cx (:layout slide-layers) (:aesthetic slide-layers) (:interactive slide-layers))}
   [:div {:class (atoms/cx "absolute -top-40 -right-40 w-[30rem] h-[30rem] rounded-full bg-brand/10 blur-3xl")}]
   [:div {:class (atoms/cx "absolute -bottom-40 -left-40 w-[30rem] h-[30rem] rounded-full bg-purple-900/20 blur-3xl")}]
   [:div {:class (atoms/cx "relative z-10 max-w-5xl w-full px-8 md:px-12 flex flex-col md:flex-row items-center gap-12 md:gap-16")}
    
    ;; Left Column: Taste Labs style halftone graphic card
    [:div {:class (atoms/cx "w-full md:w-1/2 flex justify-center opacity-0 -translate-x-12 transition-all duration-[1200ms] ease-out [.slide-in-view_&]:opacity-100 [.slide-in-view_&]:translate-x-0 delay-200")}
     [:div {:class "relative border border-content/12 bg-base p-2 shadow-2xl group overflow-hidden w-full max-w-md"}
      [:div {:class "absolute inset-0 bg-brand/10 opacity-0 group-hover:opacity-100 transition-opacity duration-500 pointer-events-none z-10"}]
      [:img {:src "/starting-soon.png"
             :alt "About to Start"
             :class "w-full aspect-[2/1] object-cover filter grayscale contrast-125 saturate-0 transition-transform duration-700 group-hover:scale-[1.03]"}]
      [:div {:class "mt-2 flex justify-between font-mono text-[8px] tracking-[0.2em] text-content/40 uppercase px-1"}
       [:span "[DECAY MODEL // STARTING SOON (TM)]"]
       [:span "TASTE-098"]]]]
    
    ;; Right Column: Form, Header, and Cybernetic Etymology
    [:div {:class (atoms/cx "w-full md:w-1/2 text-center md:text-left flex flex-col justify-center")}
     [:h2 {:class (atoms/cx "font-serif text-4xl md:text-5xl mb-8 tracking-widest uppercase text-content opacity-0 translate-y-8 transition-all duration-[1000ms] ease-out [.slide-in-view_&]:opacity-100 [.slide-in-view_&]:translate-y-0 delay-300")} "02 / UJ-TRANSMISSION"]
     [:div {:class (atoms/cx "opacity-0 translate-y-8 transition-all duration-[1000ms] ease-out [.slide-in-view_&]:opacity-100 [.slide-in-view_&]:translate-y-0 delay-500")}
      [mol/newsletter-form]]
     [:div {:class (atoms/cx "opacity-0 translate-y-8 transition-all duration-[1000ms] ease-out [.slide-in-view_&]:opacity-100 [.slide-in-view_&]:translate-y-0 delay-700")}
      [:div {:class "text-[9px] font-mono text-content/35 max-w-xs mx-auto md:mx-0 mt-12 leading-relaxed border-t border-content/10 pt-6 uppercase tracking-[0.15em] text-left"}
       "trans·mis·sion  / trænzˈmɪʃən /" [:br]
       "ethnography: community routing via SMTP" [:br]
       "nodes online: 0x8F21 // Tokyo Edge" [:br]
       "system: no noise. only pure signal feedback."]]]]])
