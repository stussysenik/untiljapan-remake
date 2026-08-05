(ns untiljapan.components.atoms
  (:require [clojure.string :as str]))

;; --- CSS Layer Compiler (OpenSpec §2) ---
(defn cx [& classes]
  (str/join " " (remove empty? classes)))

;; ── pixel manifest ─────────────────────────────────────────────
;; The deck is a locked frame: 100vw × 100vh. It is read, never
;; scrolled. One slide per viewport; slides swap through the state
;; machine. Every element occupies a cell of the 12-column editorial
;; grid or a named chrome slot. Nothing is placed twice.
;;
;;   frame (flex row, h-screen w-screen, overflow hidden)
;;   ├── page  (relative flex-1) — the experience
;;   │     layers: atmosphere(0) < content(10) < chrome(50) < transition(100)
;;   │     slots:  nav top · counter bottom-left · hud bottom-right · progress bottom
;;   └── rail  (out of flow when closed; flex sibling when open)
;;
;; Grid: 12 columns · gap-x-8 (2rem) · edge px-12 md:px-20.
(def layer
  {:atmosphere "z-0"
   :content    "z-10"
   :chrome     "z-50"
   :transition "z-100"})

(def grid
  {:edge "px-12 md:px-20"})

(defn col [n]
  (str "col-span-" n))

(defn col-start [n]
  (str "col-start-" n))

;; --- Numerals: roman only, or a glyph — never raw digits ---
(def ^:private roman-digits
  [[1000 "M"] [900 "CM"] [500 "D"] [400 "CD"] [100 "C"] [90 "XC"]
   [50 "L"] [40 "XL"] [10 "X"] [9 "IX"] [5 "V"] [4 "IV"] [1 "I"]])

(defn roman [n]
  (loop [n (int n) out ""]
    (if (or (zero? n) (neg? n))
      out
      (let [[v sym] (first (filter (fn [[v _]] (<= v n)) roman-digits))]
        (recur (- n v) (str out sym))))))

(defn ticks [lit total]
  (str (apply str (repeat lit "▮"))
       (apply str (repeat (- total lit) "▯"))))

(defn cells [lit total]
  (str (apply str (repeat lit "◉"))
       (apply str (repeat (- total lit) "◯"))))

;; --- Icons ---

(defn icon-play []
  [:svg {:viewBox "0 0 24 24"
         :class "w-4 h-4 fill-current translate-x-px"}
   [:path {:d "M8 5v14l11-7z"}]])

(defn icon-pause []
  [:svg {:viewBox "0 0 24 24"
         :class "w-4 h-4 fill-current"}
   [:rect {:x 6 :y 5 :width 4 :height 14}]
   [:rect {:x 14 :y 5 :width 4 :height 14}]])
