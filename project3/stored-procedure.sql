DELIMITER $$
create procedure addMovie(in title varchar(100),
                          in year int,
                          in director varchar(100),
                          in price decimal(6,2),
                          in star varchar(100),
                          in genre varchar(32))
begin
    DECLARE v_movie_id VARCHAR(10);
    DECLARE v_star_id  VARCHAR(10);
    DECLARE v_genre_id INT;
    if not exists (select 1 from movies m where m.title = title) then
        if not exists (select 1 from stars s where s.name = star) then
            select concat('nm', lpad(cast(substring(max(id), 3) as unsigned) + 1, 7, '0')) into v_star_id from stars;
            insert into stars values (v_star_id, star, null);
        else
            select id into v_star_id from stars s where s.name = star;
        end if;

        if not exists (select 1 from genres g where g.name = genre) then
            insert into genres (name) values (genre);
        end if;
        select id into v_genre_id from genres g where g.name = genre;

        select concat('tt', lpad(cast(substring(max(id), 3) AS unsigned) + 1, 7, '0')) into v_movie_id from movies;
        insert into movies values (v_movie_id, title, year, director, price);
        insert into genres_in_movies values(v_genre_id, v_movie_id);
        insert into stars_in_movies values(v_star_id, v_movie_id);
    end if;
end $$
DELIMITER ;