(ns untiljapan.texture
  (:require [reagent.core :as r]
            [reagent.dom :as rdom]))

;; ── texture — the painted grain ─────────────────────────────────
;; Early-assembly stance: the texture is a buffer we own, not a CSS
;; filter. 256 × 144 logical pixels (the classic VGA pitch), scaled
;; by the compositor with pixelated sampling. Three explicit passes:
;;
;;   pass I  · scanlines — every third row lifted toward black
;;   pass II · vignette  — radial falloff weight, computed once
;;   pass III· grain     — seeded LCG noise, repainted per frame
;;
;; Deterministic: the LCG is seeded once per session, so any frame
;; can be reproduced from the seed alone. Nothing is allocated after
;; mount; the buffer is mutated in place and blitted whole. We own
;; every byte; the browser composites nothing for us.

(def ^:private w 256)
(def ^:private h 144)

(defn- lcg-next [state]
  (mod (+ (* state 1664525) 1013904223) 4294967296))

(defn texture-layer []
  (let [raf (atom nil)
        lcg (atom 0x2F6E2B1)]
    (r/create-class
     {:component-did-mount
      (fn [this]
        (let [canvas (rdom/dom-node this)
              ctx (.getContext canvas "2d")
              img (js/ImageData. w h)
              d (.-data img)
              vig (js/Float32Array. (* w h))]
          ;; pass I + II — scanlines and vignette weights, once
          (doseq [y (range h)]
            (doseq [x (range w)]
              (let [i (+ (* y w) x)
                    nx (- (/ x w) 0.5)
                    ny (- (/ y h) 0.5)
                    dist (js/Math.sqrt (+ (* nx nx) (* ny ny)))]
                (aset vig i (min 1.0 (+ 0.3 (* dist 1.25)))))))
          ;; pass III — the grain loop, seeded, framerate-independent
          (letfn [(frame []
                    (let [p (fn []
                              (let [v (mod @lcg 256)]
                                (reset! lcg (lcg-next @lcg))
                                v))]
                      (doseq [i (range (* w h))]
                        (let [a (* 4 i)
                              row-y (mod (quot i w) 3)
                              v (aget vig i)
                              grain (+ 3 (mod (p) 9))]
                          (if (= row-y 2)
                            ;; scanline — a dark band, one pixel of
                            ;; the buffer, quiet by design
                            (do (aset d a 0)
                                (aset d (+ a 1) 0)
                                (aset d (+ a 2) 0)
                                (aset d (+ a 3) (* 38 v)))
                            ;; grain — white noise, weighted by the
                            ;; vignette so the frame falls off at
                            ;; the corners like a worn lens
                            (do (aset d a 255)
                                (aset d (+ a 1) 255)
                                (aset d (+ a 2) 255)
                                (aset d (+ a 3) (* grain v))))))
                      (.putImageData ctx img 0 0)
                      (reset! raf (js/requestAnimationFrame frame))))]
            (frame))))
      :component-will-unmount
      (fn []
        (when @raf
          (js/cancelAnimationFrame @raf)
          (reset! raf nil)))
      :reagent-render
      (fn []
        [:canvas {:class "absolute inset-0 w-full h-full pointer-events-none z-[45] opacity-60"
                  :style {:imageRendering "pixelated"}}])})))
