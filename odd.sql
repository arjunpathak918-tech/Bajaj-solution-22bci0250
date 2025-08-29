SELECT 
    p.amount AS salary,
    CONCAT(e.first_name, ' ', e.last_name) AS name,
    TIMESTAMPDIFF(YEAR, e.dob, CURDATE()) AS age,
    d.department_name
FROM payments p
JOIN employee e ON p.emp_id = e.emp_id
JOIN department d ON e.department = d.department_id
WHERE DAY(p.payment_time) <> 1
  AND p.amount = (
      SELECT MAX(p2.amount)
      FROM payments p2
      WHERE DAY(p2.payment_time) <> 1
  );
