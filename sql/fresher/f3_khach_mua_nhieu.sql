-- F3. Khách mua nhiều vé (xem đề). Viết MỘT câu SELECT bên dưới, kết thúc bằng dấu ;
SELECT c.id,
       c.full_name,
       c.email,
       SUM(b.quantity) AS total_tickets
FROM customers c
JOIN bookings b ON b.customer_id = c.id
WHERE b.status = 'CONFIRMED'
GROUP BY c.id, c.full_name, c.email
HAVING SUM(b.quantity) >= 5
ORDER BY total_tickets DESC, c.id;
