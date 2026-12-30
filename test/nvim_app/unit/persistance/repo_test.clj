(ns nvim-app.unit.persistance.repo-test
  (:require
   [nvim-app.db.core :as db]
   [nvim-app.db.repo :as repo]
   [nvim-app.helpers :refer [with-database-system setup-fixtures! silent-logging]]
   [matcher-combinators.standalone :as m]
   [lazytest.core :refer [defdescribe expect it]]))

(defn- date [s] (java.sql.Date/valueOf s))

(defdescribe stars-history-test
  {:context [silent-logging]}
  (it "Returns last snapshots with stars gained per period, oldest first"
    (with-database-system sut
      (setup-fixtures! sut)
      (db/query! {:insert-into :repo_stars
                  :values (for [[period d stars] [[:week "2025-09-01" 200]
                                                  [:week "2025-09-08" 230]
                                                  [:week "2025-09-15" 260]
                                                  [:month "2025-09-01" 200]]]
                            {:repo_id 1606 :period (name period) :date (date d) :stars stars})})

      ;; fixture repo 1606 has 275 stars
      (expect (m/match? [{:date (date "2025-09-08") :stars 230 :gained 30}
                         {:date (date "2025-09-15") :stars 260 :gained 15}]
                        (repo/stars-history 1606 :week 2)))
      (expect (m/match? [{:date (date "2025-09-01") :stars 200 :gained 75}]
                        (repo/stars-history 1606 :month 12)))
      (expect (empty? (repo/stars-history 1 :week 12))))))
