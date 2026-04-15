SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE news_post;
SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO news_post (id, title, content, mediauri, publish_date, last_edit_date)
VALUES
    (1, 'Welcome to Oak & Roast!', 'We are excited to launch our new news feed. Stay tuned for updates and offers!', 'newsFeed/welcome.png', '2026-04-01', NULL),
    (2, 'Special Easter Offer', 'Get 20% off on all pastries this Easter weekend!', NULL, '2026-04-10', NULL),
    (3, 'New Menu Item: Halloumi Burger', 'Try our new Halloumi Burger, served with fresh greens and our secret sauce.', 'newsFeed/halloumi_burger.png', '2026-04-12', '2026-04-13');
