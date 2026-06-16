UPDATE users SET password_hash='$2b$12$t84Ve/2IL3ZL3VXBznVsS.VKOxCLyH3HGEM7tebxcjd9tbE8WzSUq' WHERE username='alice';
UPDATE users SET password_hash='$2b$12$bGYF.pRGlaFe5Zr2qSbKrOeY3R5hjTrs6WkrJoEmlnoG24mBlQVcS' WHERE username='bob';
UPDATE users SET password_hash='$2b$12$3wJ9sn6mcqnBF1dp5iRcC.fi1Jt0Lo250kDsQ.bxBCuXGIxFjsJ2G' WHERE username='admin';
SELECT username, password_hash FROM users;
