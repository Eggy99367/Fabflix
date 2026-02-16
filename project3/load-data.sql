DROP TABLE IF EXISTS stage_movies, stage_stars, stage_genres, stage_sim, stage_gim, stage_ratings;
CREATE TABLE stage_movies  (id TEXT, title TEXT, year TEXT, director TEXT);
CREATE TABLE stage_stars   (id TEXT, name TEXT, birthYear TEXT);
CREATE TABLE stage_genres  (csv_id TEXT, name TEXT);
CREATE TABLE stage_sim     (starId TEXT, movieId TEXT);
CREATE TABLE stage_gim     (csv_genreId TEXT, movieId TEXT);
CREATE TABLE stage_ratings (movieId TEXT, rating TEXT, numVotes TEXT);

LOAD DATA INFILE '/var/lib/mysql-files/movies.csv' INTO TABLE stage_movies FIELDS TERMINATED BY ',' OPTIONALLY ENCLOSED BY '"' ESCAPED BY '' LINES TERMINATED BY '\n' IGNORE 1 LINES;
LOAD DATA INFILE '/var/lib/mysql-files/stars.csv' INTO TABLE stage_stars FIELDS TERMINATED BY ',' OPTIONALLY ENCLOSED BY '"' ESCAPED BY '' LINES TERMINATED BY '\n' IGNORE 1 LINES;
LOAD DATA INFILE '/var/lib/mysql-files/genres.csv' INTO TABLE stage_genres FIELDS TERMINATED BY ',' OPTIONALLY ENCLOSED BY '"' ESCAPED BY '' LINES TERMINATED BY '\n' IGNORE 1 LINES;
LOAD DATA INFILE '/var/lib/mysql-files/stars_in_movies.csv' INTO TABLE stage_sim FIELDS TERMINATED BY ',' OPTIONALLY ENCLOSED BY '"' ESCAPED BY '' LINES TERMINATED BY '\n' IGNORE 1 LINES;
LOAD DATA INFILE '/var/lib/mysql-files/genres_in_movies.csv' INTO TABLE stage_gim FIELDS TERMINATED BY ',' OPTIONALLY ENCLOSED BY '"' ESCAPED BY '' LINES TERMINATED BY '\n' IGNORE 1 LINES;
LOAD DATA INFILE '/var/lib/mysql-files/ratings.csv' INTO TABLE stage_ratings FIELDS TERMINATED BY ',' OPTIONALLY ENCLOSED BY '"' ESCAPED BY '' LINES TERMINATED BY '\n' IGNORE 1 LINES;

SHOW CREATE TABLE ratings;
SHOW CREATE TABLE stars_in_movies;
SHOW CREATE TABLE genres_in_movies;
SHOW CREATE TABLE sales;

SET FOREIGN_KEY_CHECKS = 0;
SET AUTOCOMMIT = 0;

ALTER TABLE genres_in_movies DROP FOREIGN KEY genres_in_movies_ibfk_1;
ALTER TABLE genres_in_movies DROP FOREIGN KEY genres_in_movies_ibfk_2;

ALTER TABLE stars_in_movies DROP FOREIGN KEY stars_in_movies_ibfk_1;
ALTER TABLE stars_in_movies DROP FOREIGN KEY stars_in_movies_ibfk_2;

ALTER TABLE ratings DROP FOREIGN KEY ratings_ibfk_1;

ALTER TABLE sales DROP FOREIGN KEY sales_ibfk_2;

ALTER TABLE genres MODIFY id INTEGER;
ALTER TABLE genres DROP PRIMARY KEY;

ALTER TABLE movies DROP PRIMARY KEY;
ALTER TABLE stars DROP PRIMARY KEY;
ALTER TABLE ratings DROP PRIMARY KEY;
ALTER TABLE stars_in_movies DROP PRIMARY KEY;
ALTER TABLE genres_in_movies DROP PRIMARY KEY;

UPDATE stage_stars
SET
    id        = TRIM(REPLACE(REPLACE(id, '\r', ''), '\n', '')),
    name      = TRIM(REPLACE(REPLACE(name, '\r', ''), '\n', '')),
    birthYear = TRIM(REPLACE(REPLACE(birthYear, '\r', ''), '\n', ''));

UPDATE stage_stars
SET birthYear = NULL
WHERE birthYear = '';

UPDATE stage_stars
SET birthYear = NULL
WHERE birthYear IS NOT NULL
  AND birthYear NOT REGEXP '^[0-9]{4}$';

ALTER TABLE stage_stars
    MODIFY birthYear INT;

UPDATE stage_stars
SET name = LOWER(name);

UPDATE stage_movies
SET
    id       = TRIM(REPLACE(REPLACE(id, '\r', ''), '\n', '')),
    title    = TRIM(REPLACE(REPLACE(title, '\r', ''), '\n', '')),
    year     = TRIM(REPLACE(REPLACE(year, '\r', ''), '\n', '')),
    director = TRIM(REPLACE(REPLACE(director, '\r', ''), '\n', ''));

UPDATE stage_movies
SET year = NULL
WHERE year = '';

UPDATE stage_movies
SET year = NULL
WHERE year IS NOT NULL
  AND year NOT REGEXP '^[0-9]{4}$';

ALTER TABLE stage_movies
    MODIFY year INT;

UPDATE stage_movies
SET
    title = TRIM(REPLACE(REPLACE(title, '\r', ''), '\n', '')),
    director = TRIM(REPLACE(REPLACE(director, '\r', ''), '\n', ''));

UPDATE stage_sim
SET
    starId  = TRIM(REPLACE(REPLACE(starId, '\r', ''), '\n', '')),
    movieId = TRIM(REPLACE(REPLACE(movieId, '\r', ''), '\n', ''));

UPDATE stage_genres
SET
    csv_id = TRIM(REPLACE(REPLACE(csv_id, '\r', ''), '\n', '')),
    name   = TRIM(REPLACE(REPLACE(name, '\r', ''), '\n', ''));

UPDATE stage_genres
SET name = LOWER(name);

UPDATE stage_gim
SET
    csv_genreId = TRIM(REPLACE(REPLACE(csv_genreId, '\r', ''), '\n', '')),
    movieId     = TRIM(REPLACE(REPLACE(movieId, '\r', ''), '\n', ''));

UPDATE stage_ratings
SET
    movieId = TRIM(REPLACE(REPLACE(movieId, '\r', ''), '\n', '')),
    rating  = TRIM(REPLACE(REPLACE(rating, '\r', ''), '\n', '')),
    numVotes= TRIM(REPLACE(REPLACE(numVotes, '\r', ''), '\n', ''));

UPDATE stage_ratings
SET rating = NULL
WHERE rating NOT REGEXP '^[0-9.]+$';

UPDATE stage_ratings
SET numVotes = NULL
WHERE numVotes NOT REGEXP '^[0-9]+$';

ALTER TABLE stage_ratings
    MODIFY rating FLOAT,
    MODIFY numVotes INT;

# GENRE

SET @max_genre_id := (SELECT IFNULL(MAX(id), 0) FROM genres);

UPDATE stage_genres
SET name = CONCAT(
    UPPER(LEFT(name, 1)),
    LOWER(SUBSTRING(name, 2, IF(LOCATE(' ', name) > 0, LOCATE(' ', name) - 2, LENGTH(name)))),
    IF(LOCATE(' ', name) > 0,
       CONCAT(' ', UPPER(SUBSTRING(name, LOCATE(' ', name) + 1, 1)), LOWER(SUBSTRING(name, LOCATE(' ', name) + 2))),
   '')
);

SELECT 'EMPTY_GENRE_NAME' as Status, csv_id FROM stage_genres WHERE name IS NULL OR TRIM(REPLACE(REPLACE(name, '\r', ''), '\n', '')) = '';

SELECT 'NEW_GENRE_INTERNAL_DUPLICATE' as Status, name, COUNT(*) as Occurrences
FROM stage_genres
WHERE name <> ''
GROUP BY name
HAVING COUNT(*) > 1;

SELECT 'GENRE_ALREADY_EXISTS_IN_DB' as Status, sg.name
FROM (SELECT DISTINCT name FROM stage_genres) sg
     INNER JOIN genres g ON LOWER(sg.name) = LOWER(g.name);

INSERT INTO genres (id, name)
SELECT @max_genre_id := @max_genre_id + 1, temp.name
FROM (
         SELECT DISTINCT name
         FROM stage_genres
         WHERE TRIM(REPLACE(REPLACE(name, '\r', ''), '\n', '')) <> ''
     ) temp
WHERE NOT EXISTS (
    SELECT 1 FROM genres g
    WHERE LOWER(g.name) = LOWER(temp.name)
);

# STAR

SELECT 'INVALID_BIRTHYEAR_FORMAT' as Status, id, name, birthYear
FROM stage_stars
WHERE
    birthYear IS NOT NULL
    AND TRIM(REPLACE(REPLACE(birthYear, '\r', ''), '\n', '')) <> ''
    AND TRIM(REPLACE(REPLACE(birthYear, '\r', ''), '\n', '')) NOT REGEXP '^[0-9]{4}$';

SELECT 'STAR_INTERNAL_DUPLICATE' as Status, name, birthYear, COUNT(*) as Occurrences
FROM stage_stars
WHERE name <> ''
GROUP BY name, birthYear
HAVING COUNT(*) > 1;

SELECT 'STAR_ALREADY_EXISTS_IN_DB' as Status, ss.name, ss.birthYear
FROM (SELECT DISTINCT name, birthYear FROM stage_stars) ss
        INNER JOIN stars s ON LOWER(TRIM(ss.name)) = LOWER(s.name)
    AND ((ss.birthYear REGEXP '^[0-9]{4}$' AND CAST(ss.birthYear AS UNSIGNED) = s.birthYear)
        OR ((ss.birthYear IS NULL OR TRIM(ss.birthYear) = '') AND s.birthYear IS NULL)
);

SET @max_id := (SELECT CAST(SUBSTRING(MAX(id), 3) AS UNSIGNED) FROM stars);

INSERT INTO stars (id, name, birthYear)
SELECT
    CONCAT('nm', LPAD(@max_id := @max_id + 1, 7, '0')),
    temp.clean_name,
    temp.valid_birthYear
FROM (
     SELECT DISTINCT
         TRIM(name) as clean_name,
         IF(TRIM(REPLACE(REPLACE(birthYear, '\r', ''), '\n', '')) REGEXP '^[0-9]{4}$',
            CAST(TRIM(birthYear) AS UNSIGNED),
            NULL) as valid_birthYear
     FROM stage_stars
     WHERE name IS NOT NULL AND TRIM(name) <> ''
 ) temp
WHERE NOT EXISTS (
    SELECT 1 FROM stars s
    WHERE LOWER(s.name) = LOWER(temp.clean_name)
        AND (s.birthYear = temp.valid_birthYear OR (s.birthYear IS NULL AND temp.valid_birthYear IS NULL))
);

# MOVIE

SELECT 'INVALID_YEAR_FORMAT' as Status, id, title, year
FROM stage_movies
WHERE year IS NOT NULL
    AND TRIM(REPLACE(REPLACE(year, '\r', ''), '\n', '')) <> ''
    AND TRIM(REPLACE(REPLACE(year, '\r', ''), '\n', '')) NOT REGEXP '^[0-9]{4}$';

SELECT 'EMPTY_MOVIE_TITLE' as Status, id FROM stage_movies
WHERE title IS NULL OR TRIM(REPLACE(REPLACE(title, '\r', ''), '\n', '')) = '';

SELECT 'EMPTY_MOVIE_DIRECTOR' as Status, id, title FROM stage_movies
WHERE director IS NULL OR TRIM(REPLACE(REPLACE(director, '\r', ''), '\n', '')) = '';

SELECT 'MOVIE_INTERNAL_DUPLICATE' as Status, title, year, director, COUNT(*) as Occurrences
FROM stage_movies
WHERE title <> '' AND director <> ''
GROUP BY title, year, director
HAVING COUNT(*) > 1;

SELECT 'MOVIE_ALREADY_EXISTS_IN_DB' as Status, sm.title, sm.year, sm.director
FROM (SELECT DISTINCT title, year, director FROM stage_movies) sm
        INNER JOIN movies m ON LOWER(TRIM(sm.title)) = LOWER(m.title)
    AND CAST(TRIM(sm.year) AS UNSIGNED) = m.year
    AND LOWER(TRIM(sm.director)) = LOWER(m.director)
WHERE sm.year REGEXP '^[0-9]{4}$';

SET @max_movie_id := (SELECT CAST(SUBSTRING(MAX(id), 3) AS UNSIGNED) FROM movies);

INSERT INTO movies (id, title, year, director, price)
SELECT
    CONCAT('tt', LPAD(@max_movie_id := @max_movie_id + 1, 7, '0')),
    temp.clean_title,
    temp.valid_year,
    temp.clean_director,
    LEAST(19.99,
          GREATEST(4.99, (4.99 + (CAST(temp.valid_year AS SIGNED) - 1950) * 0.02))
              + (CRC32(temp.clean_title) % 501) / 100
    )
FROM (
         SELECT DISTINCT
             TRIM(title) as clean_title,
             CAST(TRIM(year) AS UNSIGNED) as valid_year,
             TRIM(director) as clean_director
         FROM stage_movies
         WHERE
             title IS NOT NULL AND TRIM(title) <> '' AND
             director IS NOT NULL AND TRIM(director) <> '' AND
             year REGEXP '^[0-9]{4}$'
     ) temp
WHERE NOT EXISTS (
    SELECT 1 FROM movies m
    WHERE LOWER(m.title) = LOWER(temp.clean_title)
      AND m.year = temp.valid_year
      AND LOWER(m.director) = LOWER(temp.clean_director)
);

# RATING

SELECT 'INVALID_RATING_VALUE' as Status, movieId, rating
FROM stage_ratings
WHERE rating NOT REGEXP '^[0-9.]+$' OR CAST(rating AS FLOAT) > 10;

SELECT 'INVALID_NUM_VOTES_VALUE' as Status, movieId, numVotes
FROM stage_ratings
WHERE numVotes NOT REGEXP '^[0-9]+$';

SELECT 'RATING_MOVIE_NOT_FOUND' as Status, sr.movieId as CSV_MovieId, sm.title
FROM stage_ratings sr
        LEFT JOIN stage_movies sm ON sr.movieId = sm.id
        LEFT JOIN movies m ON
    LOWER(TRIM(sm.title)) = LOWER(m.title) AND
    CAST(TRIM(sm.year) AS UNSIGNED) = m.year AND
    LOWER(TRIM(sm.director)) = LOWER(m.director)
WHERE m.id IS NULL AND sr.movieId <> '';

SELECT 'RATING_ALREADY_EXISTS_IN_DB' as Status, m.id as MovieId, m.title
FROM stage_ratings sr
        JOIN stage_movies sm ON sr.movieId = sm.id
        JOIN movies m ON
    LOWER(TRIM(sm.title)) = LOWER(m.title) AND
    CAST(TRIM(sm.year) AS UNSIGNED) = m.year AND
    LOWER(TRIM(sm.director)) = LOWER(m.director)
        INNER JOIN ratings r ON r.movieId = m.id;

INSERT INTO ratings (movieId, rating, numVotes)
SELECT
    m.id,
    AVG(CAST(sr.rating AS FLOAT)),
    SUM(CAST(sr.numVotes AS UNSIGNED))
FROM stage_ratings sr
         JOIN stage_movies sm ON sr.movieId = sm.id
         JOIN movies m ON
    LOWER(TRIM(sm.title)) = LOWER(m.title) AND
    CAST(TRIM(sm.year) AS UNSIGNED) = m.year AND
    LOWER(TRIM(sm.director)) = LOWER(m.director)
WHERE sr.rating REGEXP '^[0-9.]+$'
  AND sr.numVotes REGEXP '^[0-9]+$'
  AND NOT EXISTS (SELECT 1 FROM ratings r WHERE r.movieId = m.id)
GROUP BY m.id;

# STARS_IN_MOVIES

SELECT 'INVALID_RELATION_ID' as Status, starId, movieId
FROM stage_sim
WHERE starId IS NULL OR starId = '' OR movieId IS NULL OR movieId = '';

SELECT 'STAR_NOT_FOUND_FOR_RELATION' as Status, sim.starId, ss.name as StarName
FROM stage_sim sim
         LEFT JOIN stage_stars ss ON sim.starId = ss.id
         LEFT JOIN stars s ON LOWER(TRIM(ss.name)) = LOWER(s.name)
    AND (
                                  (TRIM(ss.birthYear) REGEXP '^[0-9]{4}$' AND CAST(TRIM(ss.birthYear) AS UNSIGNED) = s.birthYear)
                                      OR ((ss.birthYear IS NULL OR TRIM(ss.birthYear) = '') AND s.birthYear IS NULL)
                                  )
WHERE s.id IS NULL AND sim.starId <> '';

SELECT 'MOVIE_NOT_FOUND_FOR_RELATION' as Status, sim.movieId, sm.title as MovieTitle
FROM stage_sim sim
         LEFT JOIN stage_movies sm ON sim.movieId = sm.id
         LEFT JOIN movies m ON LOWER(TRIM(sm.title)) = LOWER(m.title)
    AND CAST(TRIM(sm.year) AS UNSIGNED) = m.year
    AND LOWER(TRIM(sm.director)) = LOWER(m.director)
WHERE m.id IS NULL AND sim.movieId <> '';

SELECT 'RELATION_ALREADY_EXISTS_IN_DB' as Status, s.id as StarId, m.id as MovieId
FROM stage_sim sim
        JOIN stage_stars ss ON sim.starId = ss.id
        JOIN stars s ON LOWER(TRIM(ss.name)) = LOWER(s.name)
    AND (
        (TRIM(ss.birthYear) REGEXP '^[0-9]{4}$' AND CAST(TRIM(ss.birthYear) AS UNSIGNED) = s.birthYear)
            OR ((ss.birthYear IS NULL OR TRIM(ss.birthYear) = '') AND s.birthYear IS NULL)
        )
            JOIN stage_movies sm ON sim.movieId = sm.id
            JOIN movies m ON LOWER(TRIM(sm.title)) = LOWER(m.title)
    AND CAST(TRIM(sm.year) AS UNSIGNED) = m.year
    AND LOWER(TRIM(sm.director)) = LOWER(m.director)
INNER JOIN stars_in_movies sim_final ON sim_final.starId = s.id AND sim_final.movieId = m.id;

INSERT IGNORE INTO stars_in_movies (starId, movieId)
SELECT s.id, m.id
FROM stage_sim sim
         JOIN stage_stars ss
              ON sim.starId = ss.id
         JOIN stars s
              ON ss.name = s.name
                  AND (
                     ss.birthYear = s.birthYear
                         OR (ss.birthYear IS NULL AND s.birthYear IS NULL)
                     )
         JOIN stage_movies sm
              ON sim.movieId = sm.id
         JOIN movies m
              ON sm.title = m.title
                  AND sm.year = m.year
                  AND sm.director = m.director
WHERE NOT EXISTS (
    SELECT 1 FROM stars_in_movies sim_final
    WHERE sim_final.starId = s.id AND sim_final.movieId = m.id
);

# GENRES_IN_MOVIES

SELECT 'INVALID_GIM_RELATION_ID' as Status, csv_genreId, movieId
FROM stage_gim
WHERE csv_genreId IS NULL OR movieId IS NULL OR movieId = '';

SELECT 'GENRE_NOT_FOUND_FOR_RELATION' as Status, gim.csv_genreId, sg.name as GenreName
FROM stage_gim gim
    LEFT JOIN stage_genres sg ON gim.csv_genreId = sg.csv_id
    LEFT JOIN genres g ON LOWER(TRIM(sg.name)) = LOWER(g.name)
WHERE g.id IS NULL AND gim.csv_genreId IS NOT NULL;

SELECT 'MOVIE_NOT_FOUND_FOR_GIM_RELATION' as Status, gim.movieId, sm.title as MovieTitle
FROM stage_gim gim
        LEFT JOIN stage_movies sm ON gim.movieId = sm.id
        LEFT JOIN movies m ON LOWER(TRIM(sm.title)) = LOWER(m.title)
    AND CAST(TRIM(sm.year) AS UNSIGNED) = m.year
    AND LOWER(TRIM(sm.director)) = LOWER(m.director)
WHERE m.id IS NULL AND gim.movieId <> '';

SELECT 'GIM_RELATION_ALREADY_EXISTS_IN_DB' as Status, g.id as GenreId, m.id as MovieId
FROM stage_gim gim
        JOIN stage_genres sg ON gim.csv_genreId = sg.csv_id
        JOIN genres g ON LOWER(TRIM(sg.name)) = LOWER(g.name)
        JOIN stage_movies sm ON gim.movieId = sm.id
        JOIN movies m ON LOWER(TRIM(sm.title)) = LOWER(m.title)
    AND CAST(TRIM(sm.year) AS UNSIGNED) = m.year
    AND LOWER(TRIM(sm.director)) = LOWER(m.director)
INNER JOIN genres_in_movies gim_final ON gim_final.genreId = g.id AND gim_final.movieId = m.id;

INSERT IGNORE INTO genres_in_movies (genreId, movieId)
SELECT DISTINCT g.id, m.id
FROM stage_gim gim
         JOIN stage_genres sg ON TRIM(REPLACE(gim.csv_genreId, '\r', '')) = TRIM(REPLACE(sg.csv_id, '\r', ''))
         JOIN genres g ON LOWER(TRIM(REPLACE(sg.name, '\r', ''))) = LOWER(TRIM(REPLACE(g.name, '\r', '')))
         JOIN stage_movies sm ON TRIM(REPLACE(gim.movieId, '\r', '')) = TRIM(REPLACE(sm.id, '\r', ''))
         JOIN movies m ON LOWER(TRIM(REPLACE(sm.title, '\r', ''))) = LOWER(m.title)
    AND CAST(TRIM(REPLACE(sm.year, '\r', '')) AS UNSIGNED) = m.year
    AND LOWER(TRIM(REPLACE(sm.director, '\r', ''))) = LOWER(TRIM(REPLACE(m.director, '\r', '')))
WHERE NOT EXISTS (
    SELECT 1 FROM genres_in_movies gim_final
    WHERE gim_final.genreId = g.id AND gim_final.movieId = m.id
);


ALTER TABLE movies ADD PRIMARY KEY (id);
ALTER TABLE stars ADD PRIMARY KEY (id);
ALTER TABLE genres ADD PRIMARY KEY (id);
ALTER TABLE genres MODIFY id INTEGER AUTO_INCREMENT;
ALTER TABLE ratings ADD PRIMARY KEY (movieId);
ALTER TABLE stars_in_movies ADD PRIMARY KEY (starId, movieId);
ALTER TABLE genres_in_movies ADD PRIMARY KEY (genreId, movieId);

ALTER TABLE genres_in_movies ADD CONSTRAINT genres_in_movies_ibfk_1 FOREIGN KEY (genreId) REFERENCES genres (id);
ALTER TABLE genres_in_movies ADD CONSTRAINT genres_in_movies_ibfk_2 FOREIGN KEY (movieId) REFERENCES movies (id);

ALTER TABLE stars_in_movies ADD CONSTRAINT stars_in_movies_ibfk_1 FOREIGN KEY (starId) REFERENCES stars (id);
ALTER TABLE stars_in_movies ADD CONSTRAINT stars_in_movies_ibfk_2 FOREIGN KEY (movieId) REFERENCES movies (id);

ALTER TABLE ratings ADD CONSTRAINT ratings_ibfk_1 FOREIGN KEY (movieId) REFERENCES movies (id);
ALTER TABLE sales ADD CONSTRAINT sales_ibfk_2 FOREIGN KEY (movieId) REFERENCES movies (id);

SET FOREIGN_KEY_CHECKS = 1;
SET AUTOCOMMIT = 1;
DROP TABLE IF EXISTS stage_movies, stage_stars, stage_genres, stage_sim, stage_gim, stage_ratings;