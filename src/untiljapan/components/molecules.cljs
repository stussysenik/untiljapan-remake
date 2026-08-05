(ns untiljapan.components.molecules
  (:require [re-frame.core :as rf]
            [untiljapan.components.atoms :as atoms]))

;; --- Navigation ---

(def nav-layers
  {:layout      (str "absolute top-0 inset-x-0 flex justify-between items-center px-12 md:px-20 py-8 select-none "
                     (:chrome atoms/layer))
   :aesthetic   "mix-blend-difference text-white font-serif tracking-[0.35em] uppercase"
   :interactive ""})

(def nav-wordmark-layers
  {:layout      ""
   :aesthetic   "text-xl"
   :interactive "cursor-pointer hover:text-brand transition-colors duration-300"})

(def nav-link-layers
  {:layout      "relative"
   :aesthetic   "text-[10px] font-sans tracking-[0.3em] uppercase font-light"
   :interactive "cursor-pointer transition-colors duration-300 hover:text-brand"})

(def nav-links
  [{:id :music :label "I / LP"}
   {:id :newsletter :label "II / TRN"}
   {:id :visualizer :label "III / SYS"}])

(defn nav-bar []
  (let [active (rf/subscribe [:active-slide])
        index  (rf/subscribe [:active-slide-index])
        theme  (rf/subscribe [:theme])]
    (fn []
      (let [count 4]
        [:nav {:class (atoms/cx (:layout nav-layers) (:aesthetic nav-layers) (:interactive nav-layers))}
         [:div {:data-cursor "link"
                :class (atoms/cx (:layout nav-wordmark-layers) (:aesthetic nav-wordmark-layers) (:interactive nav-wordmark-layers))
                :on-click #(rf/dispatch [:carousel/go-to :hero])}
          "UntilJapan"]
         [:div {:class (atoms/cx "hidden sm:flex gap-8 md:gap-12 items-center")}
          (doall
           (for [{:keys [id label]} nav-links]
             (let [active? (= id @active)]
               ^{:key id}
               [:a {:data-cursor "link"
                    :class (atoms/cx (:layout nav-link-layers) (:aesthetic nav-link-layers) (:interactive nav-link-layers))
                    :on-click #(rf/dispatch [:carousel/go-to id])}
                label
                [:span {:class (atoms/cx "absolute -bottom-2 left-0 h-px bg-brand transition-all duration-500"
                                         (if active? "w-full opacity-100" "w-0 opacity-0"))}]])))
          [:span {:class (atoms/cx "hidden sm:inline text-[10px] text-content/50 tabular-nums ml-2 font-sans")}
           (str (atoms/roman (inc @index)) " / " (atoms/roman count))]
          [:button {:data-cursor "link"
                    :class (atoms/cx "ml-4 md:ml-8 text-[9px] tracking-[0.3em] uppercase hover:text-brand transition-colors duration-300")
                    :on-click #(rf/dispatch [:theme/toggle])}
           (if (= @theme :dark) "Light" "Dark")]]]))))

;; --- Progress & Counter ---

(defn progress-bar []
  (let [index (rf/subscribe [:active-slide-index])
        count (rf/subscribe [:slide-count])]
    (fn []
      (let [pct (-> (/ (inc @index) @count) (* 100) int)]
        [:div {:class (atoms/cx (str "absolute top-0 inset-x-0 h-px bg-content/15 "
                                     (:chrome atoms/layer)))}
         [:div {:class (atoms/cx "h-px bg-brand progress-fill")
                :ref (fn [el]
                       (when el
                         (.setProperty (.-style el) "--progress" (str pct "%"))))}]]))))

(defn slide-counter []
  (let [index (rf/subscribe [:active-slide-index])
        count (rf/subscribe [:slide-count])]
    (fn []
      [:div {:class (atoms/cx (str "absolute bottom-12 left-12 md:bottom-16 md:left-20 flex items-end gap-3 "
                                   "font-serif mix-blend-difference text-white select-none "
                                   (:chrome atoms/layer)))}
       [:span {:class (atoms/cx "text-2xl")} (atoms/roman (inc @index))]
       [:span {:class (atoms/cx "text-sm text-white/40 mb-1")} (str "/ " (atoms/roman @count))]])))

;; --- Album Card ---

(def album-card-layers
  {:layout      "relative aspect-square overflow-hidden flex flex-col justify-between p-6 md:p-8"
   :aesthetic   "bg-base text-content border border-content/10"
   :interactive "group cursor-pointer transition-colors duration-500 hover:border-brand/60"})

(def remixed-albums
  [{:id :safe-travels :title "Safe Travels" :year "MMXXIV" :tracks 8 :featured? true :cat "UJ-LP-2024" :tint "from-brand/20 via-base to-base" :link "https://untiljapan.lnk.to/TrompeLoeil"}
   {:id :knowing :title "Knowing" :year "MMXXIII" :tracks 7 :featured? false :cat "UJ-EP-2023" :tint "from-base via-base to-base" :link "https://untiljapan.lnk.to/TrompeLoeil"}
   {:id :until-then :title "Until Then" :year "MMXXII" :tracks 9 :featured? false :cat "UJ-LP-2022" :tint "from-base via-brand/5 to-base" :link "https://untiljapan.lnk.to/TrompeLoeil"}
   {:id :dark-days :title "Dark Days" :year "MMXXI" :tracks 6 :featured? false :cat "UJ-LP-2021" :tint "from-base via-base to-base" :link "https://untiljapan.lnk.to/TrompeLoeil"}])

(def real-albums
  [{:id :dogfood :title "dogfood" :year "2025" :tracks 12 :featured? true :cat "UJ-LP-2025" :tint "from-brand/20 via-base to-base" :link "https://untiljapan.lnk.to/dogfood"}
   {:id :child-soldier :title "Child Soldier" :year "2025" :tracks 11 :featured? false :cat "UJ-LP-2025-CS" :tint "from-base via-base to-base" :link "https://untiljapan.lnk.to/ChildSoldier"}
   {:id :born-under-punches :title "BornUnderPunches" :year "2024" :tracks 8 :featured? false :cat "UJ-EP-2024" :tint "from-base via-brand/5 to-base" :link "https://on.soundcloud.com/zCaN0BIJaXK3742h4b"}
   {:id :trompe-loeil :title "trompe l'oeil" :year "2023" :tracks 14 :featured? false :cat "UJ-LP-2023" :tint "from-base via-base to-base" :link "https://untiljapan.lnk.to/TrompeLoeil"}])

(defn album-card [{:keys [album]}]
  (let [{:keys [year title tracks featured? cat link]} album]
    [:a {:data-cursor "card"
         :href link
         :target "_blank"
         :class "relative group w-full aspect-square flex items-center select-none block"}
     
     ;; The sliding spinning vinyl record behind the cover sleeve
     [:div {:class "absolute top-4 bottom-4 right-0 w-[92%] aspect-square rounded-full bg-[#121212] z-0 transition-all duration-700 cubic-bezier(0.16, 1, 0.3, 1) group-hover:translate-x-[45%] group-hover:rotate-180 flex items-center justify-center shadow-xl"
            :style {:background "repeating-radial-gradient(circle, #242424, #242424 1px, #101010 2px, #101010 4px)"}}
       [:div {:class "w-[30%] h-[30%] rounded-full bg-brand/85 flex items-center justify-center border border-[#161616] select-none"}
        [:div {:class "w-2.5 h-2.5 rounded-full bg-base"}]]]
     
     ;; The high-contrast paper sleeve cover (Kendrick pgLang & Frank Ocean Blonde vibe)
     [:div {:class "relative z-10 w-full h-full bg-base text-content border border-content/12 flex flex-col justify-between p-6 shadow-md transition-all duration-500 group-hover:shadow-xl group-hover:-translate-y-1"}
      
      ;; Sleeve header: release year & catalog number
      [:div {:class "flex justify-between items-start font-mono text-[9px] tracking-[0.25em] text-content/40 uppercase"}
       [:span year]
       [:span cat]]
      
      ;; Album Title and discrete catalog tags
      [:div {:class "my-auto"}
       [:h3 {:class "font-serif text-2xl md:text-3xl font-bold tracking-wide uppercase leading-tight text-content"} title]
       [:p {:class "mt-1.5 font-mono text-[8px] tracking-[0.3em] text-brand/80 uppercase font-light"} 
        (str (atoms/roman tracks) " · UJ RECORD DECK · STEREO")]]
      
      ;; Sleeve footer: Listen callout and structural Barcode
      [:div {:class "flex justify-between items-end"}
       [:span {:class "font-mono text-[9px] tracking-[0.3em] text-content/60 group-hover:text-brand transition-colors duration-300 uppercase"} 
        "Listen ↗"]
       
       ;; Minimal barcode details
       [:div {:class "flex gap-[1.5px] h-6 items-end opacity-35 group-hover:opacity-75 transition-opacity duration-500"}
        (doall
         (for [idx (range 12)]
           ^{:key idx}
           [:div {:class "bg-content"
                  :style {:width (str (nth [1 2 1 3 1 2 4 1 2 1 3 1] (mod idx 12)) "px")
                          :height "100%"}}]))]]]]))

;; --- Newsletter Form ---

(def form-layers
  {:layout      "relative flex items-center w-full"
   :aesthetic   "border-b border-content/20 focus-within:border-brand"
   :interactive "transition-colors duration-500"})

(def input-layers
  {:layout      "w-full py-4 pr-4"
   :aesthetic   "bg-transparent outline-none text-2xl text-content font-serif italic"
   :interactive ""})

(def submit-button-layers
  {:layout      "flex items-center gap-3 px-2 py-4"
   :aesthetic   "font-bold text-sm tracking-[0.3em] uppercase text-content"
   :interactive "hover:text-brand transition-colors duration-300"})

(defn newsletter-form []
  (let [newsletter (rf/subscribe [:newsletter])]
    (fn []
      (let [{:keys [status email]} @newsletter]
        (if (= status :success)
          [:div {:class (atoms/cx "text-center")}
           [:p {:class (atoms/cx "font-serif text-3xl md:text-4xl text-content")} "ようこそ // CONNECTED"]
           [:button {:class (atoms/cx (:layout submit-button-layers) "mx-auto text-content/50 hover:text-brand mt-4")
                     :on-click #(rf/dispatch [:newsletter/reset])}
            "AGAIN"]]
          [:form {:class (atoms/cx (:layout form-layers) (:aesthetic form-layers) (:interactive form-layers))
                  :on-submit (fn [e]
                               (.preventDefault e)
                               (rf/dispatch [:newsletter/submit]))}
           [:input {:type "email"
                    :id "newsletter-email"
                    :name "email"
                    :required true
                    :disabled (= status :loading)
                    :placeholder "EMAIL..."
                    :value email
                    :on-change #(rf/dispatch [:newsletter/email-changed (.. % -target -value)])
                    :class (atoms/cx (:layout input-layers) (:aesthetic input-layers)
                                     (if (= status :loading) "opacity-40 pointer-events-none" ""))}]
           [:button {:type "submit"
                     :data-cursor "link"
                     :class (atoms/cx (:layout submit-button-layers)
                                      (:aesthetic submit-button-layers)
                                      (:interactive submit-button-layers)
                                      (case status
                                        :loading "text-content/40 pointer-events-none"
                                        :error   "text-red-400"
                                        ""))}
            (if (= status :loading)
              [:span {:class (atoms/cx "w-4 h-4 border border-content/30 border-t-content rounded-full animate-spin")}]
              "ENTER")]])))))

;; --- Review Rail (outside the page experience) ---
;; Closed: a fixed chrome tab at the viewport edge, out of flow — the page
;; keeps every pixel. Open: a flex sibling column; the page yields width.
;; It is never a layer over the artwork.

(def rail-chrome
  {:frame "bg-[#1e1e1e] text-[#cccccc] font-mono border-l border-[#3a3a3a]"
   :dim   "text-[#777777]"
   :faint "text-[#555555]"})

(defn- panel-toggle [label key val]
  [:div {:class "flex items-center justify-between gap-3 px-3 py-1.5 cursor-pointer hover:bg-[#2a2a2a]"
         :on-click #(rf/dispatch [:pitch-panel/toggle key])}
   [:span {:class (atoms/cx "text-[9px] uppercase tracking-[0.25em]" (:dim rail-chrome))} label]
   [:span {:class (atoms/cx "text-[11px]" (if val "text-brand" (:faint rail-chrome)))}
    (if val "◆" "◇")]])

(defn- rail-section [title & children]
  (into
   [:div {:class "px-1"}
    [:div {:class (atoms/cx "px-2 pt-3 pb-1 text-[8px] uppercase tracking-[0.35em]" (:faint rail-chrome))}
     title]]
   children))

(defn- rail-body []
  (let [panel (rf/subscribe [:pitch-panel])
        grade (rf/subscribe [:color-mode])]
    (fn []
      (let [{:keys [animations? grid-lines? hero? music? newsletter? visualizer?]} @panel]
        [:div {:class "absolute inset-0 flex flex-col"}
         [:div {:class "flex items-center justify-between px-3 h-10 border-b border-[#3a3a3a] bg-[#2a2a2a] shrink-0"
                :on-click #(rf/dispatch [:pitch-panel/toggle :visible?])}
          [:span {:class "text-[9px] uppercase tracking-[0.35em] text-[#bbbbbb] cursor-pointer"} "Review"]
          [:span {:class (atoms/cx "text-[10px] cursor-pointer" (:faint rail-chrome))} "–"]]
         [:div {:class "flex-1 overflow-y-auto pb-4"}
          (rail-section "GLOBAL"
           (panel-toggle "Motion" :animations? animations?)
           (panel-toggle "Grid" :grid-lines? grid-lines?))
          (rail-section "GRADE"
           [:div {:class "flex items-center justify-between gap-3 px-3 py-1.5 cursor-pointer hover:bg-[#2a2a2a]"
                  :on-click #(rf/dispatch [:color-mode/toggle])
                  :data-cursor "link"}
            [:span {:class (atoms/cx "text-[9px] uppercase tracking-[0.25em]" (:dim rail-chrome))} "Grade"]
            [:span {:class (atoms/cx "text-[11px] tracking-[0.2em]" (if (= @grade :chroma) "text-brand" (:faint rail-chrome)))}
             (if (= @grade :chroma) "CHROMA" "MONO")]])
          (rail-section "SLIDES"
           (panel-toggle "I · Hero" :hero? hero?)
           (panel-toggle "II · Catalog" :music? music?)
           (panel-toggle "III · Transmission" :newsletter? newsletter?)
           (panel-toggle "IV · The Void" :visualizer? visualizer?))
          (rail-section "NODES"
           [:div {:class "px-3 py-1 space-y-1"}
            [:a {:href "https://untiljapan-remake-46w5dr4sz-senik.vercel.app" :target "_blank"
                 :class "block text-brand/90 hover:underline cursor-pointer text-[9px] tracking-[0.15em]"}
             "I · f8da8d1 — INITIAL CLJS"]
            [:a {:href "https://untiljapan-remake-j2dqfctrt-senik.vercel.app" :target "_blank"
                 :class "block text-brand/90 hover:underline cursor-pointer text-[9px] tracking-[0.15em]"}
             "II · f2a8f97 — TRANSITION WIP"]
            [:a {:href "https://untiljapan-remake-lgw4ye28i-senik.vercel.app" :target "_blank"
                 :class "block text-brand/90 hover:underline cursor-pointer text-[9px] tracking-[0.15em]"}
             "III · 018d0fc — THEME REDESIGN"]
            [:a {:href "https://untiljapan-remake-git-main-senik.vercel.app" :target "_blank"
                 :class "block text-[#bb99ff] hover:underline cursor-pointer font-bold text-[9px] tracking-[0.15em] animate-pulse"}
             "IV · CURRENT — BRAND REDESIGN"]])
          [:div {:class (atoms/cx "mt-4 px-3 text-[8px] uppercase tracking-[0.35em]" (:faint rail-chrome))}
           "UNTILJAPAN · REVIEW DECK vII"]]]))))

(defn review-panel []
  (let [panel (rf/subscribe [:pitch-panel])]
    (fn []
      (let [{:keys [visible?]} @panel]
        (if visible?
          [:div {:class (atoms/cx "relative h-screen w-72 shrink-0 overflow-hidden select-none"
                                  (:frame rail-chrome))}
           [rail-body]]
          [:div {:class "fixed right-0 top-1/2 -translate-y-1/2 z-[9999] group"
                 :on-click #(rf/dispatch [:pitch-panel/toggle :visible?])}
           [:div {:class (atoms/cx "flex items-center gap-2 bg-[#1e1e1e] border border-[#3a3a3a] border-r-0 py-4 pl-2 pr-1.5 cursor-pointer hover:bg-[#2a2a2a] transition-colors duration-300")
                  :data-cursor "link"}
            [:span {:class "w-1 h-1 rounded-full bg-brand"}]
            [:span {:class (atoms/cx "text-[8px] uppercase tracking-[0.4em] [writing-mode:vertical-rl] rotate-180"
                                     (:dim rail-chrome) "group-hover:text-[#bbbbbb] transition-colors duration-300")}
             "Review"]]])))))
