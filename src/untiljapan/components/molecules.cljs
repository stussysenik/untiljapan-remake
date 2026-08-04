(ns untiljapan.components.molecules
  (:require [re-frame.core :as rf]
            [untiljapan.components.atoms :as atoms]))

;; --- Navigation ---

(def nav-layers
  {:layout      "fixed top-0 inset-x-0 z-50 flex justify-between items-center px-12 md:px-20 py-8 select-none"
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
  [{:id :music :label "01 / LP"}
   {:id :newsletter :label "02 / TRN"}
   {:id :visualizer :label "03 / SYS"}])

(defn nav-bar []
  (let [active (rf/subscribe [:active-slide])
        index  (rf/subscribe [:active-slide-index])
        theme  (rf/subscribe [:theme])]
    (fn []
      (let [count 4]
        [:nav {:class (atoms/cx (:layout nav-layers) (:aesthetic nav-layers) (:interactive nav-layers))}
         [:div {:class (atoms/cx (:layout nav-wordmark-layers) (:aesthetic nav-wordmark-layers) (:interactive nav-wordmark-layers))
                :on-click #(rf/dispatch [:carousel/go-to :hero])}
          "UntilJapan"]
         [:div {:class (atoms/cx "flex gap-8 md:gap-12 items-center")}
          (doall
           (for [{:keys [id label]} nav-links]
             (let [active? (= id @active)]
               ^{:key id}
               [:a {:class (atoms/cx (:layout nav-link-layers) (:aesthetic nav-link-layers) (:interactive nav-link-layers))
                    :on-click #(rf/dispatch [:carousel/go-to id])}
                label
                [:span {:class (atoms/cx "absolute -bottom-2 left-0 h-px bg-brand transition-all duration-500"
                                         (if active? "w-full opacity-100" "w-0 opacity-0"))}]])))
          [:span {:class (atoms/cx "text-[10px] text-content/50 tabular-nums ml-2 font-sans")}
           (str "0" (inc @index) " / 0" count)]
          [:button {:class (atoms/cx "ml-4 md:ml-8 text-[9px] tracking-[0.3em] uppercase hover:text-brand transition-colors duration-300")
                    :on-click #(rf/dispatch [:theme/toggle])}
           (if (= @theme :dark) "Light" "Dark")]]]))))

;; --- Progress & Counter ---

(defn progress-bar []
  (let [index (rf/subscribe [:active-slide-index])
        count (rf/subscribe [:slide-count])]
    (fn []
      (let [pct (-> (/ (inc @index) @count) (* 100) int)]
        [:div {:class (atoms/cx "fixed bottom-0 inset-x-0 z-50 h-px bg-content/15")}
         [:div {:class (atoms/cx "h-px bg-brand progress-fill")
                :ref (fn [el]
                       (when el
                         (.setProperty (.-style el) "--progress" (str pct "%"))))}]]))))

(defn slide-counter []
  (let [index (rf/subscribe [:active-slide-index])
        count (rf/subscribe [:slide-count])]
    (fn []
      [:div {:class (atoms/cx "fixed bottom-12 left-12 md:bottom-16 md:left-20 z-50 flex items-end gap-2 font-serif mix-blend-difference text-white select-none")}
       [:span {:class (atoms/cx "text-2xl tabular-nums")} (str "0" (inc @index))]
       [:span {:class (atoms/cx "text-sm text-white/40 tabular-nums mb-1")} (str "/ 0" @count)]])))

;; --- Album Card ---

(def album-card-layers
  {:layout      "relative aspect-square overflow-hidden flex flex-col justify-between p-6 md:p-8"
   :aesthetic   "bg-base text-content border border-content/10"
   :interactive "group cursor-pointer transition-colors duration-500 hover:border-brand/60"})

(def albums
  [{:id :safe-travels :title "Safe Travels" :year "2024" :tracks 8 :featured? true :cat "UJ-LP-2024" :tint "from-brand/20 via-base to-base"}
   {:id :knowing :title "Knowing" :year "2023" :tracks 7 :featured? false :cat "UJ-EP-2023" :tint "from-base via-base to-base"}
   {:id :until-then :title "Until Then" :year "2022" :tracks 9 :featured? false :cat "UJ-LP-2022" :tint "from-base via-brand/5 to-base"}
   {:id :dark-days :title "Dark Days" :year "2021" :tracks 6 :featured? false :cat "UJ-LP-2021" :tint "from-base via-base to-base"}])

(defn album-card [{:keys [album]}]
  (let [{:keys [year title tracks featured? cat]} album]
    [:div {:class "relative group w-full aspect-square flex items-center select-none"}
     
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
        (str "[0" tracks " / UJ-RECORD-DECK / STEREO]")]]
      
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

;; --- Pitch Panel (Dear ImGui style) ---

(defn pitch-panel []
  (let [panel (rf/subscribe [:pitch-panel])]
    (fn []
      (let [{:keys [visible? animations? grid-lines? hero? music? newsletter? visualizer?]} @panel]
        [:div {:class (atoms/cx "fixed top-28 right-12 md:top-32 md:right-20 z-[9999] font-mono text-[10px] sm:text-xs select-none")}
         (if visible?
           [:div {:class (atoms/cx "bg-[#1e1e1e] text-[#cccccc] border border-[#444444] p-1 w-64 shadow-2xl")}
            [:div {:class (atoms/cx "bg-[#2d2d2d] px-2 py-1 flex justify-between items-center cursor-pointer")
                   :on-click #(rf/dispatch [:pitch-panel/toggle :visible?])}
             [:span "Designer Review Panel"]
             [:span {:class "text-[#888888]"} "[-]"]]
            [:div {:class (atoms/cx "p-2 space-y-2")}
             (let [render-toggle (fn [label key val]
                                   [:div {:class (atoms/cx "flex items-center gap-2 cursor-pointer hover:bg-[#333333] px-1 py-0.5 rounded")
                                          :on-click #(rf/dispatch [:pitch-panel/toggle key])}
                                    [:div {:class (atoms/cx "w-3 h-3 border border-[#666666] flex items-center justify-center")}
                                     (when val [:div {:class "w-2 h-2 bg-[#fb875e]"}])]
                                    [:span label]])]
               [:div
                [:div {:class "text-[#888888] mb-1 uppercase tracking-widest text-[9px]"} "Global Config"]
                (render-toggle "Enable Animations (CNC)" :animations? animations?)
                (render-toggle "Show Precision Grid" :grid-lines? grid-lines?)
                [:div {:class "h-px bg-[#444444] my-2"}]
                [:div {:class "text-[#888888] mb-1 uppercase tracking-widest text-[9px]"} "Layer Visibility"]
                (render-toggle "Hero Section" :hero? hero?)
                (render-toggle "Discography" :music? music?)
                (render-toggle "Community Form" :newsletter? newsletter?)
                (render-toggle "The Void (Visualizer)" :visualizer? visualizer?)
                [:div {:class "h-px bg-[#444444] my-2"}]
                [:div {:class "text-[#888888] mb-1 uppercase tracking-widest text-[9px]"} "Git Pipeline Nodes"]
                [:div {:class "space-y-1 mt-1 text-[9px] font-mono"}
                 [:a {:href "https://untiljapan-remake-46w5dr4sz-senik.vercel.app"
                      :target "_blank"
                      :class "block text-brand hover:underline cursor-pointer"}
                  "● Node 1 (f8da8d1) — Initial CLJS"]
                 [:a {:href "https://untiljapan-remake-j2dqfctrt-senik.vercel.app"
                      :target "_blank"
                      :class "block text-brand hover:underline cursor-pointer"}
                  "● Node 2 (f2a8f97) — Transition WIP"]
                 [:a {:href "https://untiljapan-remake-lgw4ye28i-senik.vercel.app"
                      :target "_blank"
                      :class "block text-brand hover:underline cursor-pointer"}
                  "● Node 3 (018d0fc) — Theme Redesign"]
                 [:a {:href "https://untiljapan-remake-git-main-senik.vercel.app"
                      :target "_blank"
                      :class "block text-[#bb99ff] hover:underline cursor-pointer font-bold animate-pulse"}
                  "● Node 4 (Current) — Brand Redesign"]]])]]
           [:div {:class (atoms/cx "bg-[#1e1e1e] text-[#cccccc] border border-[#444444] px-2 py-1 cursor-pointer shadow-lg")
                  :on-click #(rf/dispatch [:pitch-panel/toggle :visible?])}
            "Review Panel [+]"] ) ] ) ) ) )
