(ns untiljapan.palette
  (:require [clojure.string :as str]))

;; ── palette — one source of truth ───────────────────────────────
;; Brand color lives in --c-accent (spec/manifest.json :: grade),
;; set by the mono/chroma class on the root. Canvas painters sample
;; it through this one reader; the value is cached and invalidated
;; by the theme/grade toggles so painters never go stale.

(def ^:private accent (atom nil))

(defn accent-rgb []
  (or @accent
      (reset! accent
              (let [v (some-> (js/getComputedStyle js/document.documentElement)
                              (.getPropertyValue "--c-accent")
                              str/trim)]
                (if (str/blank? v) "168, 85, 247" v)))))

(defn invalidate! []
  (reset! accent nil))
