CREATE TABLE repo_stars (
    repo_id INTEGER NOT NULL REFERENCES repos(id) ON DELETE CASCADE,
    period TEXT NOT NULL CHECK (period IN ('week', 'month')),
    date DATE NOT NULL, -- Start of the period: Monday for week, 1st for month
    stars INTEGER NOT NULL, -- Number of stars at the start of the period
    PRIMARY KEY (repo_id, period, date)
);
--;;

-- Seed the current week and month from existing start-of-period counts
INSERT INTO repo_stars (repo_id, period, date, stars)
SELECT id, 'week', date_trunc('week', CURRENT_DATE)::date, stars_week
FROM repos
WHERE stars_week > 0;
--;;

INSERT INTO repo_stars (repo_id, period, date, stars)
SELECT id, 'month', date_trunc('month', CURRENT_DATE)::date, stars_month
FROM repos
WHERE stars_month > 0;
