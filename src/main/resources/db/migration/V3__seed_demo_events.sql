-- Two fictional demo events with 100 seats each. All seats start FREE (column default).

INSERT INTO event (id, name, venue, starts_at) VALUES
	(1, 'TicketFlow Demo: Club Concert', 'Demo Club', '2027-03-12T19:00:00Z'),
	(2, 'TicketFlow Demo: Dev Conference', 'Demo Conference Centre', '2027-04-20T08:00:00Z');

-- Ids were inserted explicitly, so move the identity past them.
ALTER TABLE event ALTER COLUMN id RESTART WITH 3;

-- Event 1: sectors A and B, rows 1-5, seats 1-10.
INSERT INTO seat (event_id, sector, row_no, seat_no)
SELECT 1, sector, row_no, seat_no
FROM unnest(ARRAY['A', 'B']) AS sector,
	generate_series(1, 5) AS row_no,
	generate_series(1, 10) AS seat_no;

-- Event 2: sector Balcony rows 1-2, sector Floor rows 1-8, seats 1-10.
INSERT INTO seat (event_id, sector, row_no, seat_no)
SELECT 2, 'Balcony', row_no, seat_no
FROM generate_series(1, 2) AS row_no,
	generate_series(1, 10) AS seat_no;

INSERT INTO seat (event_id, sector, row_no, seat_no)
SELECT 2, 'Floor', row_no, seat_no
FROM generate_series(1, 8) AS row_no,
	generate_series(1, 10) AS seat_no;
