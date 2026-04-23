package dhi.ticket.repository;

import dhi.ticket.model.Ticket;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class ExcelTicketRepository implements TicketRepository {

    private static final String FILE_NAME = "tickets.xlsx";

    @Override
    public Set<Ticket> getTickets() {
        return new HashSet<>();
    }

    @Override
    public void saveTicket(Ticket ticket) {
    }

    @Override
    public void deleteTicket(Ticket ticket) {
    }

    @Override
    public void saveTickets(Collection<Ticket> tickets) {
        try (Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Tickets");

            // En-têtes
            String[] headers = {
                "ID", "Titre", "Description", "Priorité",
                "Demandeur", "Service", "Date Incident",
                "Statut", "Assigné à", "Créé le"
            };

            Row headerRow = sheet.createRow(0);
            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Données
            int rowNum = 1;
            for (Ticket t : tickets) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(t.getId());
                row.createCell(1).setCellValue(t.getTitle());
                row.createCell(2).setCellValue(t.getDescription());
                row.createCell(3).setCellValue(t.getPriority().name());
                row.createCell(4).setCellValue(t.getRequester());
                row.createCell(5).setCellValue(t.getService());
                row.createCell(6).setCellValue(t.getOccurredAt() != null ? t.getOccurredAt().toString() : "");
                row.createCell(7).setCellValue(t.getStatus().name());
                row.createCell(8).setCellValue(t.getAssignedTo() != null ? t.getAssignedTo() : "Non assigné");
                row.createCell(9).setCellValue(t.getCreatedAt() != null ? t.getCreatedAt().toString() : "");
            }

            // Ajuster largeur colonnes
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Sauvegarder le fichier
            try (FileOutputStream fos = new FileOutputStream(FILE_NAME)) {
                workbook.write(fos);
            }

            System.out.println("✅ Fichier Excel créé : " + FILE_NAME);

        } catch (IOException e) {
            System.err.println("❌ Erreur lors de la création du fichier Excel : " + e.getMessage());
        }
    }
}
