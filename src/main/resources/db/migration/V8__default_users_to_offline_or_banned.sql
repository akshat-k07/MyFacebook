UPDATE users
SET status = 'OFFLINE'
 WHERE id IN (1,2,3,5);

 UPDATE users
 SET status = 'BANNED'
  WHERE id  = 4;