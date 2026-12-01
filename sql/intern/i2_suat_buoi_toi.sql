-- I2. Suất chiếu buổi tối còn ghế (xem đề). Viết MỘT câu SELECT bên dưới, kết thúc bằng dấu ;
SELECT s.id AS showtime_id,
       m.title AS movie_title,
       r.name AS room_name,
       s.start_time,
       s.price,
       s.available_seats
FROM showtimes s
JOIN movies m ON m.id = s.movie_id
JOIN rooms r ON r.id = s.room_id
WHERE CAST(s.start_time AS TIME) >= '18:00:00'
  AND s.available_seats > 0
ORDER BY s.start_time, s.id;
