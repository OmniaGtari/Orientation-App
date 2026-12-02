package tn.hide.orientation.config;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.hide.orientation.scoring.*;

/**
 * Member 4 - FR-8.2 / NFR-6: loads the reference data (bac sections, subjects,
 * Score FG coefficients) from src/main/resources/seed/*.csv when the website starts.
 *
 * Source of the coefficients: Guide d'orientation universitaire 2026
 * (Ministere de l'Enseignement Superieur), "Formule globale (FG)" table.
 *
 * Safe to run on every start: a row that is already in the database is skipped,
 * so nothing is ever inserted twice and admin edits are not overwritten.
 */
@Component
@Order(1)
public class ReferenceDataLoader implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(ReferenceDataLoader.class);

    private final BacSectionRepository sections;
    private final SubjectRepository subjects;
    private final ReferenceDataRepository coefficients;

    public ReferenceDataLoader(BacSectionRepository sections, SubjectRepository subjects,
                               ReferenceDataRepository coefficients) {
        this.sections = sections;
        this.subjects = subjects;
        this.coefficients = coefficients;
    }

    @Override
    @Transactional
    public void run(String... args) {
        int newSections = 0, newSubjects = 0, newCoefficients = 0;

        // 1. bac_sections.csv  ->  code,name
        for (String[] row : readCsv("seed/bac_sections.csv")) {
            if (sections.findByCode(row[0]).isEmpty()) {
                sections.save(new BacSection(row[0], row[1]));
                newSections++;
            }
        }

        // 2. subjects.csv  ->  code,name
        for (String[] row : readCsv("seed/subjects.csv")) {
            if (subjects.findByCode(row[0]).isEmpty()) {
                subjects.save(new Subject(row[0], row[1]));
                newSubjects++;
            }
        }

        // 3. coefficients.csv  ->  section_code,subject_code,coefficient,year
        for (String[] row : readCsv("seed/coefficients.csv")) {
            BacSection section = sections.findByCode(row[0]).orElseThrow(() ->
                    new IllegalStateException("coefficients.csv: unknown section " + row[0]));
            Subject subject = subjects.findByCode(row[1]).orElseThrow(() ->
                    new IllegalStateException("coefficients.csv: unknown subject " + row[1]));
            BigDecimal coefficient = new BigDecimal(row[2]);
            int year = Integer.parseInt(row[3]);
            if (!coefficients.existsBySectionAndSubjectAndYear(section, subject, year)) {
                coefficients.save(new FormulaCoefficient(section, subject, coefficient, year));
                newCoefficients++;
            }
        }

        log.info("Reference data loaded: {} new sections, {} new subjects, {} new coefficients",
                newSections, newSubjects, newCoefficients);
    }

    /** Reads a CSV file from the classpath, skips the header line and empty lines. */
    static List<String[]> readCsv(String path) {
        List<String[]> rows = new ArrayList<>();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(
                new ClassPathResource(path).getInputStream(), StandardCharsets.UTF_8))) {
            in.readLine(); // header
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] cells = line.split(",");
                for (int i = 0; i < cells.length; i++) cells[i] = cells[i].trim();
                rows.add(cells);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + path, e);
        }
        return rows;
    }
}
