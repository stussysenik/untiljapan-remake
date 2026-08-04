(ns untiljapan.db)

(def slides
  [{:id :hero}
   {:id :music}
   {:id :newsletter}
   {:id :visualizer}])

(def default-db
  {:active-slide :hero
   :slides       slides
   :theme        :dark
   :newsletter   {:status :idle
                  :email  ""}
   :audio        {:playing? false
                  :volume   0.6}
   :transition   {:status :idle ; :idle, :switching, :resolving
                  :from   nil
                  :to     nil}
   :pitch-panel  {:visible?    true
                  :animations? true
                  :grid-lines? true
                  :hero?       true
                  :music?      true
                  :newsletter? true
                  :visualizer? true}})
