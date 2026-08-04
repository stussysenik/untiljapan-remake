(ns untiljapan.components.atoms
  (:require [clojure.string :as str]))

;; --- CSS Layer Compiler (OpenSpec §2) ---
(defn cx [& classes]
  (str/join " " (remove empty? classes)))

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
