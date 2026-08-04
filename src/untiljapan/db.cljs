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
                  :volume   0.6}})
