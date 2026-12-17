SELECT
    c.id_cursant,
    CONCAT(c.nume, ' ', c.prenume) AS nume_complet,
    c.data_nastere,
    TIMESTAMPDIFF(YEAR, c.data_nastere, CURDATE()) AS varsta,
    COALESCE(c.email, 'Lipsa email') AS email,
    COALESCE(c.telefon, 'Lipsa telefon') AS telefon
FROM cursant c
ORDER BY c.nume, c.prenume;

SELECT id_cursant, nume, prenume, email, telefon
FROM cursant
WHERE email IS NULL OR telefon IS NULL;

SELECT
    i.id_instructor,
    CONCAT(i.nume, ' ', i.prenume) AS nume_instructor,
    COALESCE(i.atestat, 'Fara atestat') AS atestat,
    ct.nume_utilizator,
    ct.rol
FROM instructor i
JOIN cont ct ON ct.id_cont = i.id_cont
ORDER BY i.nume, i.prenume;

SELECT cod, descriere, varsta_minima, pret
FROM categorie
ORDER BY pret DESC;

SELECT
    id_vehicul,
    marca,
    model,
    nr_inmatriculare,
    data_expirare_itp,
    DATEDIFF(data_expirare_itp, CURDATE()) AS zile_ramase_itp,
    data_expirare_asigurare,
    DATEDIFF(data_expirare_asigurare, CURDATE()) AS zile_ramase_rca
FROM vehicul
ORDER BY LEAST(
    COALESCE(DATEDIFF(data_expirare_itp, CURDATE()), 99999),
    COALESCE(DATEDIFF(data_expirare_asigurare, CURDATE()), 99999)
) ASC;

SELECT
    id_vehicul,
    CONCAT(marca, ' ', model) AS vehicul,
    nr_inmatriculare,
    data_expirare_itp,
    data_expirare_asigurare,
    CASE
        WHEN data_expirare_itp < CURDATE() OR data_expirare_asigurare < CURDATE() THEN 'EXPIRAT'
        WHEN DATEDIFF(data_expirare_itp, CURDATE()) <= 30
          OR DATEDIFF(data_expirare_asigurare, CURDATE()) <= 30 THEN 'EXPIRA IN <= 30 ZILE'
        ELSE 'OK'
    END AS status_documente
FROM vehicul
WHERE data_expirare_itp <= DATE_ADD(CURDATE(), INTERVAL 30 DAY)
   OR data_expirare_asigurare <= DATE_ADD(CURDATE(), INTERVAL 30 DAY)
ORDER BY LEAST(data_expirare_itp, data_expirare_asigurare);

SELECT id_serie, cod_serie, data_start, data_finalizare
FROM serie
WHERE data_finalizare IS NULL
ORDER BY data_start DESC;

SELECT id_sala, denumire, capacitate
FROM sala
ORDER BY capacitate DESC;

SELECT id_dosar, id_cursant, id_serie, cod_categorie, data_inscriere, status, fisa_medicala
FROM dosar_inscriere
WHERE status = 'activ' AND fisa_medicala = 0;

SELECT id_sedinta, data_ora, durata_minute, calificativ, observatii, id_dosar, id_instructor, id_vehicul
FROM sedinta_practica
WHERE status = 'efectuata'
  AND data_ora >= '2026-12-01 00:00:00'
  AND data_ora <  '2027-01-01 00:00:00'
ORDER BY data_ora ASC;

SELECT id_sedinta, data_ora, calificativ, observatii, id_dosar, id_instructor
FROM sedinta_practica
WHERE status = 'efectuata'
  AND calificativ IN ('Satisfăcător', 'Nesatisfăcător')
ORDER BY data_ora DESC;

SELECT id_plata, data_plata, metoda_plata, suma, id_dosar
FROM plata
WHERE suma >= 1000.00
  AND metoda_plata IN ('card', 'transfer bancar')
ORDER BY data_plata DESC, suma DESC;

SELECT
    d.id_dosar,
    d.data_inscriere,
    d.status AS status_dosar,
    IF(d.fisa_medicala = 1, 'Da', 'Nu') AS are_fisa_medicala,
    CONCAT(c.nume, ' ', c.prenume) AS cursant,
    ct.nume_utilizator AS user_cursant,
    s.cod_serie,
    cat.cod AS categorie,
    cat.descriere AS descriere_categorie,
    cat.pret AS tarif_categorie
FROM dosar_inscriere d
JOIN cursant c      ON c.id_cursant = d.id_cursant
JOIN cont ct        ON ct.id_cont = c.id_cont
JOIN serie s        ON s.id_serie = d.id_serie
JOIN categorie cat  ON cat.cod = d.cod_categorie
ORDER BY s.cod_serie, d.id_dosar;

SELECT
    sp.id_sedinta,
    sp.data_ora,
    ADDTIME(sp.data_ora, SEC_TO_TIME(sp.durata_minute * 60)) AS data_ora_sfarsit,
    sp.durata_minute,
    sp.status,
    sp.calificativ,
    sp.observatii,
    CONCAT(c.nume, ' ', c.prenume) AS cursant,
    d.cod_categorie AS categorie,
    CONCAT(i.nume, ' ', i.prenume) AS instructor,
    CONCAT(v.marca, ' ', v.model, ' (', v.nr_inmatriculare, ')') AS vehicul
FROM sedinta_practica sp
JOIN dosar_inscriere d ON d.id_dosar = sp.id_dosar
JOIN cursant c         ON c.id_cursant = d.id_cursant
JOIN instructor i      ON i.id_instructor = sp.id_instructor
JOIN vehicul v         ON v.id_vehicul = sp.id_vehicul
ORDER BY sp.data_ora DESC;

SELECT
    st.id_sedinta,
    st.tema,
    st.data_ora,
    st.durata_minute,
    s.cod_serie,
    sa.denumire AS sala,
    sa.capacitate
FROM sedinta_teoretica st
JOIN serie s ON s.id_serie = st.id_serie
JOIN sala sa ON sa.id_sala = st.id_sala
ORDER BY st.data_ora ASC;

SELECT
    p.id_plata,
    p.data_plata,
    p.metoda_plata,
    p.suma,
    d.id_dosar,
    CONCAT(c.nume, ' ', c.prenume) AS cursant,
    d.cod_categorie AS categorie,
    s.cod_serie
FROM plata p
JOIN dosar_inscriere d ON d.id_dosar = p.id_dosar
JOIN cursant c         ON c.id_cursant = d.id_cursant
JOIN serie s           ON s.id_serie = d.id_serie
ORDER BY p.data_plata DESC, p.id_plata DESC;

SELECT
    e.id_examen,
    e.tip_examen,
    e.data_examen,
    COALESCE(e.rezultat, 'neefectuat') AS rezultat,
    d.id_dosar,
    CONCAT(c.nume, ' ', c.prenume) AS cursant,
    d.cod_categorie AS categorie,
    s.cod_serie
FROM examen e
JOIN dosar_inscriere d ON d.id_dosar = e.id_dosar
JOIN cursant c         ON c.id_cursant = d.id_cursant
JOIN serie s           ON s.id_serie = d.id_serie
ORDER BY e.data_examen DESC, e.id_examen DESC;

SELECT
    ind.id_indisponibilitate,
    ind.data,
    ind.ora_inceput,
    ind.ora_sfarsit,
    COALESCE(ind.motiv, 'Nespecificat') AS motiv,
    CASE
        WHEN ind.id_cursant IS NOT NULL AND ind.id_instructor IS NULL THEN 'cursant'
        WHEN ind.id_instructor IS NOT NULL AND ind.id_cursant IS NULL THEN 'instructor'
        ELSE 'INVALID'
    END AS tip_persoana,
    COALESCE(
        CONCAT(c.nume, ' ', c.prenume),
        CONCAT(i.nume, ' ', i.prenume)
    ) AS persoana
FROM indisponibilitate ind
LEFT JOIN cursant c    ON c.id_cursant = ind.id_cursant
LEFT JOIN instructor i ON i.id_instructor = ind.id_instructor
ORDER BY ind.data, ind.ora_inceput;

SELECT cat.cod, cat.descriere, cat.pret
FROM categorie cat
LEFT JOIN dosar_inscriere d ON d.cod_categorie = cat.cod
WHERE d.id_dosar IS NULL;

SELECT
    d.id_dosar,
    CONCAT(c.nume, ' ', c.prenume) AS cursant,
    d.cod_categorie,
    cat.pret AS suma_datorata,
    d.data_inscriere
FROM dosar_inscriere d
JOIN cursant c      ON c.id_cursant = d.id_cursant
JOIN categorie cat  ON cat.cod = d.cod_categorie
LEFT JOIN plata p   ON p.id_dosar = d.id_dosar
WHERE p.id_plata IS NULL;

SELECT
    d.id_dosar,
    CONCAT(c.nume, ' ', c.prenume) AS cursant,
    d.cod_categorie,
    s.cod_serie
FROM dosar_inscriere d
JOIN cursant c    ON c.id_cursant = d.id_cursant
JOIN serie s      ON s.id_serie = d.id_serie
LEFT JOIN examen e ON e.id_dosar = d.id_dosar
WHERE e.id_examen IS NULL
ORDER BY d.id_dosar;

SELECT
    i.id_instructor,
    CONCAT(i.nume, ' ', i.prenume) AS instructor,
    i.atestat
FROM instructor i
LEFT JOIN sedinta_practica sp
       ON sp.id_instructor = i.id_instructor
      AND sp.status = 'programata'
WHERE sp.id_sedinta IS NULL;

SELECT
    d.id_dosar,
    CONCAT(c.nume, ' ', c.prenume) AS cursant,
    s.cod_serie,
    d.cod_categorie AS categorie,
    cat.pret AS pret_total,
    COUNT(p.id_plata) AS nr_plati,
    COALESCE(SUM(p.suma), 0.00) AS total_achitat,
    cat.pret - COALESCE(SUM(p.suma), 0.00) AS rest_plata,
    ROUND(COALESCE(SUM(p.suma), 0.00) * 100.0 / NULLIF(cat.pret, 0), 2) AS procent_achitat,
    CASE
        WHEN COALESCE(SUM(p.suma), 0.00) = 0 THEN 'neachitat'
        WHEN COALESCE(SUM(p.suma), 0.00) < cat.pret THEN 'partial'
        WHEN COALESCE(SUM(p.suma), 0.00) = cat.pret THEN 'achitat integral'
        ELSE 'supraplatit'
    END AS status_plata
FROM dosar_inscriere d
JOIN cursant c     ON c.id_cursant = d.id_cursant
JOIN serie s       ON s.id_serie = d.id_serie
JOIN categorie cat ON cat.cod = d.cod_categorie
LEFT JOIN plata p  ON p.id_dosar = d.id_dosar
GROUP BY d.id_dosar, c.nume, c.prenume, s.cod_serie, d.cod_categorie, cat.pret
ORDER BY rest_plata DESC, d.id_dosar;

SELECT
    d.id_dosar,
    CONCAT(c.nume, ' ', c.prenume) AS cursant,
    COALESCE(c.telefon, '-') AS telefon,
    d.cod_categorie,
    cat.pret AS pret_total,
    COALESCE(SUM(p.suma), 0.00) AS total_achitat,
    cat.pret - COALESCE(SUM(p.suma), 0.00) AS rest_plata
FROM dosar_inscriere d
JOIN cursant c     ON c.id_cursant = d.id_cursant
JOIN categorie cat ON cat.cod = d.cod_categorie
LEFT JOIN plata p  ON p.id_dosar = d.id_dosar
GROUP BY d.id_dosar, c.nume, c.prenume, c.telefon, d.cod_categorie, cat.pret
HAVING rest_plata > 0
ORDER BY rest_plata DESC;

SELECT
    p.metoda_plata,
    COUNT(*) AS nr_tranzactii,
    SUM(p.suma) AS total_incasat,
    ROUND(AVG(p.suma), 2) AS media_plata,
    ROUND(SUM(p.suma) * 100.0 / (SELECT SUM(suma) FROM plata), 2) AS pondere_procent
FROM plata p
GROUP BY p.metoda_plata
ORDER BY total_incasat DESC;

SELECT
    DATE_FORMAT(data_plata, '%Y-%m') AS luna,
    COUNT(*) AS nr_plati,
    SUM(suma) AS total_incasat
FROM plata
GROUP BY DATE_FORMAT(data_plata, '%Y-%m')
ORDER BY luna ASC;

SELECT
    cat.cod,
    cat.descriere,
    cat.pret,
    COUNT(DISTINCT d.id_dosar) AS nr_dosare,
    COUNT(DISTINCT d.id_dosar) * cat.pret AS valoare_contractata,
    COALESCE(SUM(p.suma), 0.00) AS total_incasat,
    (COUNT(DISTINCT d.id_dosar) * cat.pret) - COALESCE(SUM(p.suma), 0.00) AS restant_categorie
FROM categorie cat
LEFT JOIN dosar_inscriere d ON d.cod_categorie = cat.cod
LEFT JOIN plata p           ON p.id_dosar = d.id_dosar
GROUP BY cat.cod, cat.descriere, cat.pret
ORDER BY nr_dosare DESC, cat.cod;

SELECT
    i.id_instructor,
    CONCAT(i.nume, ' ', i.prenume) AS instructor,
    COUNT(sp.id_sedinta) AS total_sedinte,
    SUM(CASE WHEN sp.status = 'efectuata' THEN 1 ELSE 0 END) AS efectuate,
    SUM(CASE WHEN sp.status = 'programata' THEN 1 ELSE 0 END) AS programate,
    SUM(CASE WHEN sp.status = 'anulata' THEN 1 ELSE 0 END) AS anulate,
    ROUND(SUM(CASE WHEN sp.status = 'efectuata' THEN sp.durata_minute ELSE 0 END) / 60.0, 2) AS ore_efectuate,
    ROUND(
        SUM(CASE WHEN sp.status = 'anulata' THEN 1 ELSE 0 END) * 100.0
        / NULLIF(COUNT(sp.id_sedinta), 0),
        2
    ) AS rata_anulare_procent
FROM instructor i
LEFT JOIN sedinta_practica sp ON sp.id_instructor = i.id_instructor
GROUP BY i.id_instructor, i.nume, i.prenume
ORDER BY ore_efectuate DESC;

SELECT
    d.id_dosar,
    CONCAT(c.nume, ' ', c.prenume) AS cursant,
    d.cod_categorie,
    COUNT(sp.id_sedinta) AS sedinte_efectuate,
    SUM(CASE WHEN sp.calificativ = 'Foarte bine' THEN 1 ELSE 0 END) AS foarte_bine,
    SUM(CASE WHEN sp.calificativ = 'Bine' THEN 1 ELSE 0 END) AS bine,
    SUM(CASE WHEN sp.calificativ = 'Satisfăcător' THEN 1 ELSE 0 END) AS satisfacator,
    SUM(CASE WHEN sp.calificativ = 'Nesatisfăcător' THEN 1 ELSE 0 END) AS nesatisfacator,
    SUM(CASE WHEN sp.calificativ IS NULL THEN 1 ELSE 0 END) AS fara_calificativ
FROM dosar_inscriere d
JOIN cursant c ON c.id_cursant = d.id_cursant
LEFT JOIN sedinta_practica sp
       ON sp.id_dosar = d.id_dosar AND sp.status = 'efectuata'
GROUP BY d.id_dosar, c.nume, c.prenume, d.cod_categorie
ORDER BY d.id_dosar;

SELECT
    i.id_instructor,
    CONCAT(i.nume, ' ', i.prenume) AS instructor,
    SUM(CASE WHEN sp.calificativ = 'Foarte bine' THEN 1 ELSE 0 END) AS foarte_bine,
    SUM(CASE WHEN sp.calificativ = 'Bine' THEN 1 ELSE 0 END) AS bine,
    SUM(CASE WHEN sp.calificativ = 'Satisfăcător' THEN 1 ELSE 0 END) AS satisfacator,
    SUM(CASE WHEN sp.calificativ = 'Nesatisfăcător' THEN 1 ELSE 0 END) AS nesatisfacator,
    ROUND(
        AVG(CASE sp.calificativ
            WHEN 'Foarte bine' THEN 4
            WHEN 'Bine' THEN 3
            WHEN 'Satisfăcător' THEN 2
            WHEN 'Nesatisfăcător' THEN 1
            ELSE NULL
        END), 2
    ) AS scor_mediu_calificativ
FROM instructor i
LEFT JOIN sedinta_practica sp
       ON sp.id_instructor = i.id_instructor AND sp.status = 'efectuata'
GROUP BY i.id_instructor, i.nume, i.prenume
ORDER BY scor_mediu_calificativ DESC;

SELECT
    v.id_vehicul,
    CONCAT(v.marca, ' ', v.model) AS vehicul,
    v.nr_inmatriculare,
    SUM(CASE WHEN sp.status = 'efectuata' THEN 1 ELSE 0 END) AS sedinte_efectuate,
    SUM(CASE WHEN sp.status = 'programata' THEN 1 ELSE 0 END) AS sedinte_viitoare,
    ROUND(SUM(CASE WHEN sp.status = 'efectuata' THEN sp.durata_minute ELSE 0 END) / 60.0, 2) AS total_ore_rulate,
    v.data_expirare_itp,
    v.data_expirare_asigurare
FROM vehicul v
LEFT JOIN sedinta_practica sp ON sp.id_vehicul = v.id_vehicul
GROUP BY v.id_vehicul, v.marca, v.model, v.nr_inmatriculare, v.data_expirare_itp, v.data_expirare_asigurare
ORDER BY total_ore_rulate DESC;

SELECT
    d.id_dosar,
    CONCAT(c.nume, ' ', c.prenume) AS cursant,
    d.cod_categorie,
    ROUND(SUM(CASE WHEN sp.status = 'efectuata' THEN sp.durata_minute ELSE 0 END) / 60.0, 2) AS ore_efectuate,
    ROUND(SUM(CASE WHEN sp.status = 'programata' THEN sp.durata_minute ELSE 0 END) / 60.0, 2) AS ore_programate,
    SUM(CASE WHEN sp.status = 'anulata' THEN 1 ELSE 0 END) AS sedinte_anulate
FROM dosar_inscriere d
JOIN cursant c ON c.id_cursant = d.id_cursant
LEFT JOIN sedinta_practica sp ON sp.id_dosar = d.id_dosar
GROUP BY d.id_dosar, c.nume, c.prenume, d.cod_categorie
ORDER BY ore_efectuate DESC;

SELECT
    tip_examen,
    COUNT(*) AS total_examene,
    SUM(CASE WHEN rezultat = 'admis' THEN 1 ELSE 0 END) AS admisi,
    SUM(CASE WHEN rezultat = 'respins' THEN 1 ELSE 0 END) AS respinsi,
    SUM(CASE WHEN rezultat IS NULL THEN 1 ELSE 0 END) AS in_asteptare,
    ROUND(
        SUM(CASE WHEN rezultat = 'admis' THEN 1 ELSE 0 END) * 100.0
        / NULLIF(SUM(CASE WHEN rezultat IN ('admis', 'respins') THEN 1 ELSE 0 END), 0),
        2
    ) AS rata_promovare_procent
FROM examen
GROUP BY tip_examen;

SELECT
    st.id_sedinta,
    s.cod_serie,
    st.tema,
    st.data_ora,
    sa.denumire AS sala,
    sa.capacitate,
    COUNT(DISTINCT d.id_cursant) AS cursanti_serie,
    sa.capacitate - COUNT(DISTINCT d.id_cursant) AS locuri_libere
FROM sedinta_teoretica st
JOIN serie s ON s.id_serie = st.id_serie
JOIN sala sa ON sa.id_sala = st.id_sala
LEFT JOIN dosar_inscriere d
       ON d.id_serie = s.id_serie AND d.status = 'activ'
GROUP BY st.id_sedinta, s.cod_serie, st.tema, st.data_ora, sa.denumire, sa.capacitate
ORDER BY st.data_ora;

SELECT
    i.id_instructor,
    CONCAT(i.nume, ' ', i.prenume) AS instructor,
    COUNT(sp.id_sedinta) AS nr_sedinte_efectuate
FROM instructor i
JOIN sedinta_practica sp
  ON sp.id_instructor = i.id_instructor
 AND sp.status = 'efectuata'
GROUP BY i.id_instructor, i.nume, i.prenume
HAVING COUNT(sp.id_sedinta) > 25
ORDER BY nr_sedinte_efectuate DESC;

SELECT *
FROM (
    SELECT
        d.id_dosar,
        CONCAT(c.nume, ' ', c.prenume) AS cursant,
        cat.pret - COALESCE(SUM(p.suma), 0.00) AS rest_plata
    FROM dosar_inscriere d
    JOIN cursant c     ON c.id_cursant = d.id_cursant
    JOIN categorie cat ON cat.cod = d.cod_categorie
    LEFT JOIN plata p  ON p.id_dosar = d.id_dosar
    GROUP BY d.id_dosar, c.nume, c.prenume, cat.pret
    HAVING rest_plata > 0
) AS restante
WHERE restante.rest_plata > (
    SELECT AVG(r2.rest_plata)
    FROM (
        SELECT cat2.pret - COALESCE(SUM(p2.suma), 0.00) AS rest_plata
        FROM dosar_inscriere d2
        JOIN categorie cat2 ON cat2.cod = d2.cod_categorie
        LEFT JOIN plata p2  ON p2.id_dosar = d2.id_dosar
        GROUP BY d2.id_dosar, cat2.pret
        HAVING rest_plata > 0
    ) AS r2
)
ORDER BY restante.rest_plata DESC;

SELECT id_plata, id_dosar, data_plata, metoda_plata, suma
FROM plata
WHERE suma > (SELECT AVG(suma) FROM plata)
ORDER BY suma DESC;

SELECT
    d.id_dosar,
    CONCAT(c.nume, ' ', c.prenume) AS cursant,
    d.cod_categorie
FROM dosar_inscriere d
JOIN cursant c ON c.id_cursant = d.id_cursant
WHERE EXISTS (
    SELECT 1
    FROM sedinta_practica sp
    WHERE sp.id_dosar = d.id_dosar
      AND sp.calificativ = 'Nesatisfăcător'
)
ORDER BY d.id_dosar;

SELECT
    c.id_cursant,
    CONCAT(c.nume, ' ', c.prenume) AS cursant
FROM cursant c
WHERE NOT EXISTS (
    SELECT 1
    FROM dosar_inscriere d
    JOIN sedinta_practica sp ON sp.id_dosar = d.id_dosar
    WHERE d.id_cursant = c.id_cursant
      AND sp.status = 'anulata'
)
ORDER BY c.nume, c.prenume;

SELECT
    i.id_instructor,
    CONCAT(i.nume, ' ', i.prenume) AS instructor,
    COUNT(sp.id_sedinta) AS sedinte_efectuate
FROM instructor i
JOIN sedinta_practica sp ON sp.id_instructor = i.id_instructor
WHERE sp.status = 'efectuata'
GROUP BY i.id_instructor, i.nume, i.prenume
HAVING COUNT(sp.id_sedinta) >= ALL (
    SELECT COUNT(*)
    FROM sedinta_practica
    WHERE status = 'efectuata'
    GROUP BY id_instructor
);

SELECT
    d.id_dosar,
    CONCAT(c.nume, ' ', c.prenume) AS cursant,
    sp.data_ora AS ultima_sedinta,
    sp.calificativ,
    sp.observatii
FROM sedinta_practica sp
JOIN dosar_inscriere d ON d.id_dosar = sp.id_dosar
JOIN cursant c         ON c.id_cursant = d.id_cursant
WHERE sp.status = 'efectuata'
  AND sp.data_ora = (
      SELECT MAX(sp2.data_ora)
      FROM sedinta_practica sp2
      WHERE sp2.id_dosar = sp.id_dosar
        AND sp2.status = 'efectuata'
  )
ORDER BY d.id_dosar;

SELECT
    p.id_dosar,
    CONCAT(c.nume, ' ', c.prenume) AS cursant,
    p.data_plata AS data_ultima_plata,
    p.metoda_plata,
    p.suma
FROM plata p
JOIN dosar_inscriere d ON d.id_dosar = p.id_dosar
JOIN cursant c         ON c.id_cursant = d.id_cursant
WHERE p.id_plata = (
    SELECT p2.id_plata
    FROM plata p2
    WHERE p2.id_dosar = p.id_dosar
    ORDER BY p2.data_plata DESC, p2.id_plata DESC
    LIMIT 1
)
ORDER BY p.id_dosar;

SELECT
    d.id_dosar,
    CONCAT(c.nume, ' ', c.prenume) AS cursant,
    d.cod_categorie,
    cat.pret
FROM dosar_inscriere d
JOIN cursant c     ON c.id_cursant = d.id_cursant
JOIN categorie cat ON cat.cod = d.cod_categorie
WHERE (
    SELECT COALESCE(SUM(p.suma), 0)
    FROM plata p
    WHERE p.id_dosar = d.id_dosar
) >= cat.pret
AND NOT EXISTS (
    SELECT 1
    FROM examen e
    WHERE e.id_dosar = d.id_dosar
);

SELECT v.id_vehicul, v.marca, v.model, v.nr_inmatriculare
FROM vehicul v
WHERE v.data_expirare_itp >= DATE(@slot_start)
  AND v.data_expirare_asigurare >= DATE(@slot_start)
  AND NOT EXISTS (
      SELECT 1
      FROM sedinta_practica sp
      WHERE sp.id_vehicul = v.id_vehicul
        AND sp.status IN ('programata', 'efectuata')
        AND sp.data_ora < @slot_end
        AND ADDTIME(sp.data_ora, SEC_TO_TIME(sp.durata_minute * 60)) > @slot_start
  );

SELECT i.id_instructor, CONCAT(i.nume, ' ', i.prenume) AS instructor
FROM instructor i
WHERE NOT EXISTS (
    SELECT 1
    FROM sedinta_practica sp
    WHERE sp.id_instructor = i.id_instructor
      AND sp.status IN ('programata', 'efectuata')
      AND sp.data_ora < @slot_end
      AND ADDTIME(sp.data_ora, SEC_TO_TIME(sp.durata_minute * 60)) > @slot_start
)
AND NOT EXISTS (
    SELECT 1
    FROM indisponibilitate ind
    WHERE ind.id_instructor = i.id_instructor
      AND ind.data = DATE(@slot_start)
      AND ind.ora_inceput < TIME(@slot_end)
      AND ind.ora_sfarsit > TIME(@slot_start)
);

WITH stats_instructori AS (
    SELECT
        i.id_instructor,
        CONCAT(i.nume, ' ', i.prenume) AS instructor,
        COUNT(sp.id_sedinta) AS sedinte_efectuate,
        ROUND(COALESCE(SUM(sp.durata_minute), 0) / 60.0, 2) AS ore_efectuate
    FROM instructor i
    LEFT JOIN sedinta_practica sp
           ON sp.id_instructor = i.id_instructor AND sp.status = 'efectuata'
    GROUP BY i.id_instructor, i.nume, i.prenume
)
SELECT
    ROW_NUMBER() OVER (ORDER BY ore_efectuate DESC, id_instructor) AS nr_crt,
    RANK() OVER (ORDER BY ore_efectuate DESC) AS pozitie_rank,
    DENSE_RANK() OVER (ORDER BY ore_efectuate DESC) AS pozitie_dense_rank,
    instructor,
    sedinte_efectuate,
    ore_efectuate,
    ROUND(ore_efectuate * 100.0 / NULLIF(SUM(ore_efectuate) OVER (), 0), 2) AS cota_ore_procent
FROM stats_instructori
ORDER BY nr_crt;

WITH evolutie_cursanti AS (
    SELECT
        d.id_dosar,
        CONCAT(c.nume, ' ', c.prenume) AS cursant,
        d.cod_categorie,
        COUNT(sp.id_sedinta) AS total_efectuate,
        SUM(CASE WHEN sp.calificativ = 'Foarte bine' THEN 1 ELSE 0 END) AS nr_fb,
        SUM(CASE WHEN sp.calificativ = 'Nesatisfăcător' THEN 1 ELSE 0 END) AS nr_nesat
    FROM dosar_inscriere d
    JOIN cursant c ON c.id_cursant = d.id_cursant
    JOIN sedinta_practica sp
      ON sp.id_dosar = d.id_dosar AND sp.status = 'efectuata'
    GROUP BY d.id_dosar, c.nume, c.prenume, d.cod_categorie
    HAVING COUNT(sp.id_sedinta) >= 3
)
SELECT
    RANK() OVER (ORDER BY (nr_fb * 100.0 / total_efectuate) DESC) AS loc,
    id_dosar,
    cursant,
    cod_categorie,
    total_efectuate,
    nr_fb,
    nr_nesat,
    ROUND(nr_fb * 100.0 / total_efectuate, 2) AS procent_foarte_bine
FROM evolutie_cursanti
ORDER BY loc, total_efectuate DESC;

SELECT
    p.id_plata,
    p.data_plata,
    CONCAT(c.nume, ' ', c.prenume) AS cursant,
    p.metoda_plata,
    p.suma,
    LAG(p.suma) OVER (ORDER BY p.data_plata, p.id_plata) AS plata_anterioara,
    SUM(p.suma) OVER (ORDER BY p.data_plata, p.id_plata) AS total_cumulat,
    SUM(p.suma) OVER (PARTITION BY p.id_dosar ORDER BY p.data_plata, p.id_plata) AS cumulat_pe_dosar
FROM plata p
JOIN dosar_inscriere d ON d.id_dosar = p.id_dosar
JOIN cursant c         ON c.id_cursant = d.id_cursant
ORDER BY p.data_plata, p.id_plata;

SELECT
    sp.id_dosar,
    CONCAT(c.nume, ' ', c.prenume) AS cursant,
    sp.data_ora AS sedinta_curenta,
    LAG(sp.data_ora) OVER (PARTITION BY sp.id_dosar ORDER BY sp.data_ora) AS sedinta_anterioara,
    DATEDIFF(
        sp.data_ora,
        LAG(sp.data_ora) OVER (PARTITION BY sp.id_dosar ORDER BY sp.data_ora)
    ) AS zile_distanta,
    sp.calificativ
FROM sedinta_practica sp
JOIN dosar_inscriere d ON d.id_dosar = sp.id_dosar
JOIN cursant c         ON c.id_cursant = d.id_cursant
WHERE sp.status = 'efectuata'
ORDER BY sp.id_dosar, sp.data_ora;

WITH utilizare_vehicule AS (
    SELECT
        v.id_vehicul,
        CONCAT(v.marca, ' ', v.model) AS vehicul,
        v.nr_inmatriculare,
        COUNT(sp.id_sedinta) AS nr_sedinte,
        ROUND(COALESCE(SUM(sp.durata_minute), 0) / 60.0, 2) AS total_ore
    FROM vehicul v
    LEFT JOIN sedinta_practica sp
           ON sp.id_vehicul = v.id_vehicul AND sp.status = 'efectuata'
    GROUP BY v.id_vehicul, v.marca, v.model, v.nr_inmatriculare
),
clasament AS (
    SELECT
        *,
        DENSE_RANK() OVER (ORDER BY total_ore DESC) AS rang,
        ROUND(total_ore * 100.0 / NULLIF(SUM(total_ore) OVER (), 0), 2) AS pondere_flota_procent
    FROM utilizare_vehicule
)
SELECT rang, vehicul, nr_inmatriculare, nr_sedinte, total_ore, pondere_flota_procent
FROM clasament
WHERE rang <= 3
ORDER BY rang, nr_inmatriculare;

WITH plati_dosar AS (
    SELECT id_dosar, COALESCE(SUM(suma), 0.00) AS total_achitat
    FROM plata
    GROUP BY id_dosar
),
ore_dosar AS (
    SELECT
        id_dosar,
        ROUND(SUM(CASE WHEN status = 'efectuata' THEN durata_minute ELSE 0 END) / 60.0, 2) AS ore_efectuate
    FROM sedinta_practica
    GROUP BY id_dosar
),
examene_dosar AS (
    SELECT
        id_dosar,
        MAX(CASE WHEN tip_examen = 'teoretic' AND rezultat = 'admis' THEN 1 ELSE 0 END) AS teoretic_admis,
        MAX(CASE WHEN tip_examen = 'practic'  AND rezultat = 'admis' THEN 1 ELSE 0 END) AS practic_admis
    FROM examen
    GROUP BY id_dosar
)
SELECT
    d.id_dosar,
    CONCAT(c.nume, ' ', c.prenume) AS cursant,
    d.cod_categorie,
    d.fisa_medicala,
    cat.pret,
    COALESCE(pd.total_achitat, 0.00) AS total_achitat,
    COALESCE(od.ore_efectuate, 0.00) AS ore_efectuate,
    COALESCE(ed.teoretic_admis, 0) AS teoretic_admis,
    COALESCE(ed.practic_admis, 0) AS practic_admis,
    CASE
        WHEN COALESCE(ed.practic_admis, 0) = 1 THEN 'PERMIS OBTINUT'
        WHEN d.fisa_medicala = 0 THEN 'LIPSA FISA MEDICALA'
        WHEN COALESCE(pd.total_achitat, 0.00) < cat.pret THEN 'RESTANTA PLATA'
        WHEN COALESCE(od.ore_efectuate, 0.00) < 15 THEN 'ORE INSUFICIENTE (<15h)'
        WHEN COALESCE(ed.teoretic_admis, 0) = 0 THEN 'ELIGIBIL TEORETIC'
        ELSE 'ELIGIBIL PRACTIC'
    END AS status_eligibilitate
FROM dosar_inscriere d
JOIN cursant c         ON c.id_cursant = d.id_cursant
JOIN categorie cat     ON cat.cod = d.cod_categorie
LEFT JOIN plati_dosar pd   ON pd.id_dosar = d.id_dosar
LEFT JOIN ore_dosar od     ON od.id_dosar = d.id_dosar
LEFT JOIN examene_dosar ed ON ed.id_dosar = d.id_dosar
WHERE d.status = 'activ'
ORDER BY status_eligibilitate, d.id_dosar;

WITH RECURSIVE zile AS (
    SELECT CAST('2026-12-18' AS DATE) AS zi
    UNION ALL
    SELECT DATE_ADD(zi, INTERVAL 1 DAY)
    FROM zile
    WHERE zi < '2026-12-24'
),
sed_pe_zi AS (
    SELECT
        DATE(data_ora) AS zi,
        COUNT(*) AS nr_sedinte_active,
        ROUND(SUM(durata_minute) / 60.0, 2) AS total_ore
    FROM sedinta_practica
    WHERE status IN ('programata', 'efectuata')
    GROUP BY DATE(data_ora)
),
ind_pe_zi AS (
    SELECT
        data AS zi,
        COUNT(*) AS nr_indisponibilitati
    FROM indisponibilitate
    GROUP BY data
)
SELECT
    z.zi,
    DAYNAME(z.zi) AS zi_saptamana,
    COALESCE(sp.nr_sedinte_active, 0) AS nr_sedinte_active,
    COALESCE(sp.total_ore, 0.00) AS total_ore,
    COALESCE(ind.nr_indisponibilitati, 0) AS nr_indisponibilitati
FROM zile z
LEFT JOIN sed_pe_zi sp ON sp.zi = z.zi
LEFT JOIN ind_pe_zi ind ON ind.zi = z.zi
ORDER BY z.zi;

SELECT
    i.id_instructor,
    CONCAT(i.nume, ' ', i.prenume) AS instructor,
    SUM(CASE WHEN DATE_FORMAT(sp.data_ora, '%Y-%m') = '2026-10' AND sp.status = 'efectuata' THEN 1 ELSE 0 END) AS oct_2026,
    SUM(CASE WHEN DATE_FORMAT(sp.data_ora, '%Y-%m') = '2026-11' AND sp.status = 'efectuata' THEN 1 ELSE 0 END) AS nov_2026,
    SUM(CASE WHEN DATE_FORMAT(sp.data_ora, '%Y-%m') = '2026-12' AND sp.status = 'efectuata' THEN 1 ELSE 0 END) AS dec_2026,
    SUM(CASE WHEN sp.status = 'efectuata' THEN 1 ELSE 0 END) AS total_efectuate
FROM instructor i
LEFT JOIN sedinta_practica sp ON sp.id_instructor = i.id_instructor
GROUP BY i.id_instructor, i.nume, i.prenume
ORDER BY total_efectuate DESC;

SELECT
    d.id_dosar,
    CONCAT(c.nume, ' ', c.prenume) AS cursant,
    s.cod_serie,
    d.cod_categorie,
    d.status,
    IF(d.fisa_medicala = 1, 'Predata', 'Lipsa') AS fisa_medicala,
    cat.pret,
    COALESCE(SUM(p.suma), 0.00) AS achitat,
    cat.pret - COALESCE(SUM(p.suma), 0.00) AS rest_de_plata
FROM cursant c
JOIN dosar_inscriere d ON d.id_cursant = c.id_cursant
JOIN serie s           ON s.id_serie = d.id_serie
JOIN categorie cat     ON cat.cod = d.cod_categorie
LEFT JOIN plata p      ON p.id_dosar = d.id_dosar
WHERE c.id_cursant = @p_id_cursant
GROUP BY d.id_dosar, c.nume, c.prenume, s.cod_serie, d.cod_categorie, d.status, d.fisa_medicala, cat.pret;

SELECT
    sp.id_sedinta,
    sp.data_ora,
    sp.durata_minute,
    sp.status,
    sp.calificativ,
    sp.observatii,
    CONCAT(i.nume, ' ', i.prenume) AS instructor,
    CONCAT(v.marca, ' ', v.model, ' (', v.nr_inmatriculare, ')') AS vehicul
FROM sedinta_practica sp
JOIN dosar_inscriere d ON d.id_dosar = sp.id_dosar
JOIN instructor i      ON i.id_instructor = sp.id_instructor
JOIN vehicul v         ON v.id_vehicul = sp.id_vehicul
WHERE d.id_cursant = @p_id_cursant
ORDER BY sp.data_ora DESC;

SELECT
    st.tema,
    st.data_ora,
    st.durata_minute,
    s.cod_serie,
    sa.denumire AS sala
FROM sedinta_teoretica st
JOIN serie s           ON s.id_serie = st.id_serie
JOIN sala sa           ON sa.id_sala = st.id_sala
JOIN dosar_inscriere d ON d.id_serie = s.id_serie
WHERE d.id_cursant = @p_id_cursant
ORDER BY st.data_ora ASC;

SELECT
    sp.id_sedinta,
    sp.data_ora,
    sp.durata_minute,
    CONCAT(c.nume, ' ', c.prenume) AS cursant,
    COALESCE(c.telefon, '-') AS telefon_cursant,
    d.cod_categorie,
    CONCAT(v.marca, ' ', v.model, ' (', v.nr_inmatriculare, ')') AS vehicul
FROM sedinta_practica sp
JOIN dosar_inscriere d ON d.id_dosar = sp.id_dosar
JOIN cursant c         ON c.id_cursant = d.id_cursant
JOIN vehicul v         ON v.id_vehicul = sp.id_vehicul
WHERE sp.id_instructor = @p_id_instructor
  AND sp.status = 'programata'
ORDER BY sp.data_ora ASC;

SELECT
    d.id_dosar,
    CONCAT(c.nume, ' ', c.prenume) AS cursant,
    d.cod_categorie,
    COUNT(CASE WHEN sp.status = 'efectuata' THEN 1 END) AS sedinte_cu_mine,
    MAX(CASE WHEN sp.status = 'efectuata' THEN sp.data_ora END) AS ultima_sedinta
FROM sedinta_practica sp
JOIN dosar_inscriere d ON d.id_dosar = sp.id_dosar
JOIN cursant c         ON c.id_cursant = d.id_cursant
WHERE sp.id_instructor = @p_id_instructor
GROUP BY d.id_dosar, c.nume, c.prenume, d.cod_categorie
ORDER BY ultima_sedinta DESC;

SELECT
    (SELECT COUNT(*) FROM cursant) AS total_cursanti,
    (SELECT COUNT(*) FROM instructor) AS total_instructori,
    (SELECT COUNT(*) FROM dosar_inscriere WHERE status = 'activ') AS dosare_active,
    (SELECT COUNT(*) FROM dosar_inscriere WHERE status = 'activ' AND fisa_medicala = 0) AS dosare_fara_fisa_med,
    (SELECT COALESCE(SUM(cat.pret), 0)
     FROM dosar_inscriere d JOIN categorie cat ON cat.cod = d.cod_categorie) AS total_contractat,
    (SELECT COALESCE(SUM(suma), 0) FROM plata) AS total_incasat,
    (SELECT COALESCE(SUM(cat.pret), 0)
     FROM dosar_inscriere d JOIN categorie cat ON cat.cod = d.cod_categorie)
    - (SELECT COALESCE(SUM(suma), 0) FROM plata) AS sold_restant_total,
    (SELECT COUNT(*) FROM sedinta_practica WHERE status = 'programata') AS sedinte_viitoare,
    (SELECT COUNT(*) FROM vehicul
     WHERE data_expirare_itp <= DATE_ADD(CURDATE(), INTERVAL 30 DAY)
        OR data_expirare_asigurare <= DATE_ADD(CURDATE(), INTERVAL 30 DAY)) AS vehicule_cu_alerte;

SELECT
    s1.id_sedinta AS sedinta_1,
    s2.id_sedinta AS sedinta_2,
    s1.data_ora AS start_1,
    s2.data_ora AS start_2,
    CONCAT_WS(', ',
        IF(s1.id_dosar = s2.id_dosar, 'DOSAR', NULL),
        IF(s1.id_instructor = s2.id_instructor, 'INSTRUCTOR', NULL),
        IF(s1.id_vehicul = s2.id_vehicul, 'VEHICUL', NULL)
    ) AS tip_conflict
FROM sedinta_practica s1
JOIN sedinta_practica s2
  ON s1.id_sedinta < s2.id_sedinta
 AND s1.status IN ('programata', 'efectuata')
 AND s2.status IN ('programata', 'efectuata')
 AND s1.data_ora < ADDTIME(s2.data_ora, SEC_TO_TIME(s2.durata_minute * 60))
 AND s2.data_ora < ADDTIME(s1.data_ora, SEC_TO_TIME(s1.durata_minute * 60))
 AND (
     s1.id_dosar = s2.id_dosar
     OR s1.id_instructor = s2.id_instructor
     OR s1.id_vehicul = s2.id_vehicul
 );

SELECT
    sp.id_sedinta,
    sp.data_ora,
    sp.durata_minute,
    ind.id_indisponibilitate,
    ind.data,
    ind.ora_inceput,
    ind.ora_sfarsit,
    ind.motiv,
    CASE
        WHEN ind.id_cursant = d.id_cursant THEN 'CURSANT'
        ELSE 'INSTRUCTOR'
    END AS persoana_in_conflict
FROM sedinta_practica sp
JOIN dosar_inscriere d   ON d.id_dosar = sp.id_dosar
JOIN indisponibilitate ind
  ON ind.data = DATE(sp.data_ora)
 AND TIME(sp.data_ora) < ind.ora_sfarsit
 AND ADDTIME(TIME(sp.data_ora), SEC_TO_TIME(sp.durata_minute * 60)) > ind.ora_inceput
 AND (ind.id_cursant = d.id_cursant OR ind.id_instructor = sp.id_instructor)
WHERE sp.status IN ('programata', 'efectuata');

SELECT
    sp.id_sedinta AS id_practica,
    sp.data_ora AS start_practica,
    st.id_sedinta AS id_teoretica,
    st.data_ora AS start_teoretica,
    st.tema,
    d.id_dosar,
    s.cod_serie
FROM sedinta_practica sp
JOIN dosar_inscriere d   ON d.id_dosar = sp.id_dosar
JOIN serie s             ON s.id_serie = d.id_serie
JOIN sedinta_teoretica st ON st.id_serie = d.id_serie
WHERE sp.status IN ('programata', 'efectuata')
  AND sp.data_ora < ADDTIME(st.data_ora, SEC_TO_TIME(st.durata_minute * 60))
  AND st.data_ora < ADDTIME(sp.data_ora, SEC_TO_TIME(sp.durata_minute * 60));

SELECT
    t1.id_sedinta AS sed_1,
    t2.id_sedinta AS sed_2,
    t1.data_ora,
    t2.data_ora AS data_ora_2,
    IF(t1.id_sala = t2.id_sala, 'SALA', 'SERIE') AS tip_conflict
FROM sedinta_teoretica t1
JOIN sedinta_teoretica t2
  ON t1.id_sedinta < t2.id_sedinta
 AND t1.data_ora < ADDTIME(t2.data_ora, SEC_TO_TIME(t2.durata_minute * 60))
 AND t2.data_ora < ADDTIME(t1.data_ora, SEC_TO_TIME(t1.durata_minute * 60))
 AND (t1.id_sala = t2.id_sala OR t1.id_serie = t2.id_serie);

SELECT
    d.id_dosar,
    CONCAT(c.nume, ' ', c.prenume) AS cursant,
    c.data_nastere,
    d.data_inscriere,
    TIMESTAMPDIFF(YEAR, c.data_nastere, d.data_inscriere) AS varsta_la_inscriere,
    d.cod_categorie,
    cat.varsta_minima
FROM dosar_inscriere d
JOIN cursant c     ON c.id_cursant = d.id_cursant
JOIN categorie cat ON cat.cod = d.cod_categorie
WHERE TIMESTAMPDIFF(YEAR, c.data_nastere, d.data_inscriere) < cat.varsta_minima;

SELECT
    d.id_dosar,
    CONCAT(c.nume, ' ', c.prenume) AS cursant,
    cat.pret,
    SUM(p.suma) AS total_platit,
    SUM(p.suma) - cat.pret AS diferenta_plus
FROM dosar_inscriere d
JOIN cursant c     ON c.id_cursant = d.id_cursant
JOIN categorie cat ON cat.cod = d.cod_categorie
JOIN plata p       ON p.id_dosar = d.id_dosar
GROUP BY d.id_dosar, c.nume, c.prenume, cat.pret
HAVING SUM(p.suma) > cat.pret;

SELECT id_examen, id_dosar, tip_examen, data_examen, rezultat
FROM examen
WHERE data_examen > CURDATE()
  AND rezultat IS NOT NULL;

SELECT id_sedinta, id_dosar, data_ora, status, calificativ, observatii
FROM sedinta_practica
WHERE status = 'efectuata'
  AND (data_ora > NOW() OR calificativ IS NULL);

SELECT
    d.id_dosar,
    CONCAT(c.nume, ' ', c.prenume) AS cursant,
    d.fisa_medicala,
    COALESCE((SELECT SUM(p.suma) FROM plata p WHERE p.id_dosar = d.id_dosar), 0) AS total_platit,
    COUNT(sp.id_sedinta) AS sedinte_efectuate
FROM dosar_inscriere d
JOIN cursant c ON c.id_cursant = d.id_cursant
JOIN sedinta_practica sp
  ON sp.id_dosar = d.id_dosar AND sp.status = 'efectuata'
GROUP BY d.id_dosar, c.nume, c.prenume, d.fisa_medicala
HAVING d.fisa_medicala = 0 OR total_platit = 0;

SELECT *
FROM indisponibilitate
WHERE (id_cursant IS NULL AND id_instructor IS NULL)
   OR (id_cursant IS NOT NULL AND id_instructor IS NOT NULL)
   OR ora_sfarsit <= ora_inceput;

SELECT ct.id_cont, ct.nume_utilizator, ct.rol
FROM cont ct
LEFT JOIN cursant c    ON c.id_cont = ct.id_cont
LEFT JOIN instructor i ON i.id_cont = ct.id_cont
WHERE ct.rol <> 'administrator'
  AND c.id_cursant IS NULL
  AND i.id_instructor IS NULL;

SELECT * FROM v_situatie_financiara_dosare WHERE rest_plata > 0;

SELECT * FROM v_alerte_vehicule WHERE status_legal <> 'VALID';

SELECT * FROM v_dashboard_kpi;