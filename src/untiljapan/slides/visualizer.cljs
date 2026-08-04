(ns untiljapan.slides.visualizer
  (:require [reagent.core :as r]
            [reagent.dom :as rdom]
            [re-frame.core :as rf]
            [untiljapan.components.atoms :as atoms]
            [untiljapan.audio :as audio]))

(def slide-layers
  {:layout      "relative w-screen h-screen flex flex-col items-center justify-center shrink-0 snap-center overflow-hidden"
   :aesthetic   "bg-silentblack text-silentwhite"
   :interactive ""})

(defonce ^:private view-state (atom {:raf nil :cleanup nil}))

;; --- Shaders ---

(def vertex-shader
  "attribute vec2 a_pos;
   void main () {
     gl_Position = vec4(a_pos, 0.0, 1.0);
   }")

(def fragment-shader
  "precision highp float;

   uniform vec2  u_res;
   uniform float u_time;
   uniform float u_bass;
   uniform float u_mid;
   uniform float u_high;
   uniform float u_level;
   uniform float u_bands[48];

   float hash (vec2 p) {
     return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453123);
   }

   void main () {
     vec2  p = (gl_FragCoord.xy - 0.5 * u_res) / u_res.y;
     float t = u_time;
     float d = length(p);
     float a = atan(p.y, p.x);

     vec3 col = mix(vec3(0.012, 0.012, 0.028), vec3(0.024, 0.022, 0.020), d * 0.6);

     float rotA  = a + t * 0.06;
     float idx   = mod(rotA / 6.283185307, 1.0);
     float band  = 0.0;
     int   iidx  = int(idx * 48.0);
     for (int i = 0; i < 48; i++) {
       if (i == iidx) { band = u_bands[i]; }
     }
     float len   = 0.20 + band * 0.62;
     float bar   = smoothstep(0.011, 0.0, abs(d - len));
     float tip   = smoothstep(0.022, 0.0, abs(d - (len + 0.014)));
     vec3  barCol = mix(vec3(0.984, 0.529, 0.369), vec3(0.51, 0.37, 1.0), idx);
     col += bar * barCol * (0.16 + u_mid * 1.3);
     col += tip * vec3(0.96) * (0.06 + u_high * 0.8);

     float pulse = 0.5 + 0.5 * sin(t * 0.7);
     float ringD = mod(d - t * 0.05, 0.12);
     float ring  = smoothstep(0.0025, 0.0, abs(ringD - 0.001));
     col += ring * mix(vec3(0.984, 0.529, 0.369), vec3(1.0), u_bass) * 0.25 * (1.0 - d);

     col += vec3(0.984, 0.529, 0.369) * (0.05 + u_bass * 0.45) * exp(-d * 9.0);
     col += vec3(0.984, 0.529, 0.369) * 0.02 * pulse * exp(-d * 3.0);

     float n = hash(gl_FragCoord.xy + fract(t) * 271.0);
     col += (n - 0.5) * 0.035;

     col *= 1.0 + u_level * 0.12;
     col *= 1.0 - smoothstep(0.55, 1.15, d);

     gl_FragColor = vec4(col, 1.0);
   }")

;; --- WebGL plumbing ---

(defn- compile-shader! [gl type source]
  (let [shader (.createShader gl type)]
    (.shaderSource gl shader source)
    (.compileShader gl shader)
    (when-not (.getShaderParameter gl shader (.-COMPILE_STATUS gl))
      (js/console.warn "shader compile error:" (.getShaderInfoLog gl shader)))
    shader))

(defn- build-program! [gl]
  (let [vs   (compile-shader! gl (.-VERTEX_SHADER gl) vertex-shader)
        fs   (compile-shader! gl (.-FRAGMENT_SHADER gl) fragment-shader)
        prog (.createProgram gl)]
    (.attachShader gl prog vs)
    (.attachShader gl prog fs)
    (.linkProgram gl prog)
    (when-not (.getProgramParameter gl prog (.-LINK_STATUS gl))
      (js/console.warn "program link error:" (.getProgramInfoLog gl prog)))
    prog))

(defn- setup-buffer! [gl]
  (let [buf   (.createBuffer gl)
        verts (js/Float32Array. #js [-1 -1 3 -1 -1 3])]
    (.bindBuffer gl (.-ARRAY_BUFFER gl) buf)
    (.bufferData gl (.-ARRAY_BUFFER gl) verts (.-STATIC_DRAW gl))
    buf))

(defn- start-gl! [gl prog raf-state]
  (let [u-res   (.getUniformLocation gl prog "u_res")
        u-time  (.getUniformLocation gl prog "u_time")
        u-bass  (.getUniformLocation gl prog "u_bass")
        u-mid   (.getUniformLocation gl prog "u_mid")
        u-high  (.getUniformLocation gl prog "u_high")
        u-level (.getUniformLocation gl prog "u_level")
        u-bands (.getUniformLocation gl prog "u_bands")
        bands   (js/Float32Array. audio/band-count)
        silence (js/Float32Array. audio/band-count)
        state   (atom {:bass 0.0 :mid 0.0 :high 0.0 :level 0.0})]
    (.useProgram gl prog)
    (let [a-pos (.getAttribLocation gl prog "a_pos")]
      (.enableVertexAttribArray gl a-pos)
      (.vertexAttribPointer gl a-pos 2 (.-FLOAT gl) false 0 0))
    (letfn [(frame []
              (let [spec (audio/spectrum!)]
                (when spec
                  (reset! state spec)
                  (.set bands (:bands spec))))
              (.viewport gl 0 0 (.-width (.-canvas gl)) (.-height (.-canvas gl)))
              (.uniform2f gl u-res (.-width (.-canvas gl)) (.-height (.-canvas gl)))
              (.uniform1f gl u-time (/ (.now js/performance) 1000.0))
              (.uniform1f gl u-bass (:bass @state))
              (.uniform1f gl u-mid (:mid @state))
              (.uniform1f gl u-high (:high @state))
              (.uniform1f gl u-level (:level @state))
              (.uniform1fv gl u-bands (if (audio/running?) bands silence))
              (.drawArrays gl (.-TRIANGLES gl) 0 3)
              (reset! raf-state (js/requestAnimationFrame frame)))]
      (frame))))

;; --- Canvas2D fallback ---

(defn- start-2d! [canvas raf-state]
  (let [ctx    (.getContext canvas "2d")
        bands  (js/Float32Array. audio/band-count)
        state  (atom {:bass 0.0})]
    (letfn [(frame []
              (let [w   (.-clientWidth canvas)
                    h   (.-clientHeight canvas)
                    dpr (or (.-devicePixelRatio js/window) 1)
                    spec (audio/spectrum!)]
                (when spec
                  (reset! state spec)
                  (.set bands (:bands spec)))
                (set! (.-width canvas) (* w dpr))
                (set! (.-height canvas) (* h dpr))
                (.setTransform ctx dpr 0 0 dpr 0 0)
                (let [grad (.createRadialGradient ctx (/ w 2) (/ h 2) 0 (/ w 2) (/ h 2) (max w h))]
                  (.addColorStop grad 0 "rgba(251,135,94,0.08)")
                  (.addColorStop grad 1 "rgba(10,10,10,1)")
                  (.fillRect ctx 0 0 w h)
                  (.fillStyle ctx grad)
                  (.fillRect ctx 0 0 w h))
                (let [cx (/ w 2) cy (/ h 2)]
                  (doseq [i (range audio/band-count)]
                    (let [ang (/ (* i 2 Math/PI) audio/band-count)
                          len (* (Math/min w h) (+ 0.10 (* 0.30 (aget bands i))))
                          x2 (+ cx (* (Math/cos ang) len))
                          y2 (+ cy (* (Math/sin ang) len))]
                      (set! (.-strokeStyle ctx)
                            (str "rgba(251,135,94," (+ 0.25 (* 0.75 (aget bands i))) ")"))
                      (set! (.-lineWidth ctx) 2)
                      (.beginPath ctx)
                      (.moveTo ctx cx cy)
                      (.lineTo ctx x2 y2)
                      (.stroke ctx))))
                (reset! raf-state (js/requestAnimationFrame frame))))]
      (frame))))

;; --- Canvas component ---

(defn- setup-size! [canvas]
  (let [dpr (or (.-devicePixelRatio js/window) 1)]
    (set! (.-width canvas) (* (.-clientWidth canvas) dpr))
    (set! (.-height canvas) (* (.-clientHeight canvas) dpr))))

(defn visualizer-canvas []
  (r/create-class
   {:component-did-mount
    (fn [this]
      (let [canvas    (rdom/dom-node this)
            raf       (atom nil)
            resize-fn (fn [] (setup-size! canvas))]
        (setup-size! canvas)
        (js/addEventListener "resize" resize-fn)
        (if-let [gl (.getContext canvas "webgl" #js {:antialias false :alpha false})]
          (let [prog (build-program! gl)]
            (setup-buffer! gl)
            (start-gl! gl prog raf))
          (start-2d! canvas raf))
        (reset! view-state
                {:raf raf
                 :cleanup (fn []
                            (js/removeEventListener "resize" resize-fn)
                            (when @raf
                              (js/cancelAnimationFrame @raf)
                              (reset! raf nil)))})))
    :component-will-unmount
    (fn []
      (when-let [cleanup (:cleanup @view-state)]
        (cleanup)
        (reset! view-state {:raf nil :cleanup nil})))
    :reagent-render
    (fn [] [:canvas {:class (atoms/cx "absolute inset-0 w-full h-full block")}])}))

;; --- Overlay controls ---

(def play-button-layers
  {:layout      "w-16 h-16 rounded-full border flex items-center justify-center"
   :aesthetic   "border-silentwhite/30 text-silentwhite"
   :interactive "transition-all duration-500"
   :dynamic     ""})

(defn audio-controls []
  (let [audio (rf/subscribe [:audio-state])]
    (fn []
      (let [{:keys [playing? volume]} @audio]
        [:div {:class (atoms/cx "flex items-center gap-8")}
         [:button {:class (atoms/cx (:layout play-button-layers)
                                   (:aesthetic play-button-layers)
                                   (:interactive play-button-layers)
                                   (if playing?
                                     "border-brand text-brand"
                                     "hover:border-brand hover:text-brand"))
                   :on-click #(rf/dispatch [:audio/toggle])}
          (if playing? [atoms/icon-pause] [atoms/icon-play])]
         [:div {:class (atoms/cx "flex items-center gap-3")}
          [:span {:class (atoms/cx "text-[9px] tracking-[0.3em] uppercase text-silentwhite/50")} "Vol"]
          [:input {:class "volume w-28"
                   :type "range" :min 0 :max 1 :step 0.01 :value volume
                   :on-change #(rf/dispatch [:audio/set-volume (js/parseFloat (.. % -target -value))])}]]
         [:div {:class (atoms/cx "flex items-center gap-2 text-[9px] tracking-[0.3em] uppercase")}
          (when playing?
            [:span {:class (atoms/cx "w-2 h-2 rounded-full bg-brand animate-pulse")}])
          [:span {:class (atoms/cx (if playing? "text-brand" "text-silentwhite/40"))}
           (if playing? "Live — Synthetic Ambience" "Tap to Listen")]]]))))

;; --- Slide ---

(defn slide-visualizer []
  (let [playing? (rf/subscribe [:audio-playing?])]
    (fn []
      [:section {:data-slide "visualizer"
                 :class (atoms/cx (:layout slide-layers) (:aesthetic slide-layers) (:interactive slide-layers))}
       [visualizer-canvas]
       [:div {:class (atoms/cx "absolute inset-0 z-10 pointer-events-none flex flex-col items-center justify-center")}
        [:p {:class (atoms/cx "font-serif text-4xl md:text-6xl text-silentwhite/90 tracking-widest text-center px-6 transition-all duration-700"
                              (if @playing? "opacity-40 scale-95" "opacity-100 scale-100 animate-pulse-soft"))}
         "The Void — Chapter +1"]
        [:p {:class (atoms/cx "mt-6 text-[10px] tracking-[0.5em] uppercase text-silentwhite/50")}
         "Audio-reactive visual field"]]
       [:div {:class (atoms/cx "absolute inset-x-0 bottom-12 z-20 flex justify-center")}
        [audio-controls]]
       [:div {:class (atoms/cx "absolute top-24 right-8 md:right-12 z-20 text-[9px] tracking-[0.4em] uppercase text-silentwhite/40 [writing-mode:vertical-rl] select-none")}
        "虚空 — The Void"]])))
