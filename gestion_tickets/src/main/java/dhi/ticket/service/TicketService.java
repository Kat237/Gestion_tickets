package dhi.ticket.service;

import dhi.ticket.model.Priority;
import dhi.ticket.model.Ticket;
import dhi.ticket.model.TicketStatus;
import dhi.ticket.repository.ExcelTicketRepository;
import dhi.ticket.repository.TicketRepository;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class TicketService {

    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    // 1. Créer un ticket
    public void openTicket(String title, String description, Priority priority,
                           String requester, String service, LocalDateTime occurredAt) {
        Ticket ticket = Ticket.openTicket(
                UUID.randomUUID().toString(),
                title, description, priority, requester, service, occurredAt
        );
        ticketRepository.saveTicket(ticket);
    }

    // 2. Lister tous les tickets
    public void presentAllTickets() {
        Set<Ticket> tickets = ticketRepository.getTickets();
        if (tickets.isEmpty()) {
            System.out.println("Aucun ticket disponible.");
            return;
        }
        tickets.forEach(t -> System.out.println(formatTicket(t)));
    }

    // 3. Rechercher un ticket par titre
    public Optional<Ticket> findTicketByTitle(String title) {
        return ticketRepository.getTickets()
                .stream()
                .filter(t -> t.getTitle().equalsIgnoreCase(title))
                .findFirst();
    }

    // 4. Filtrer par statut
    public List<Ticket> filterByStatus(TicketStatus status) {
        return ticketRepository.getTickets()
                .stream()
                .filter(t -> t.getStatus() == status)
                .collect(Collectors.toList());
    }

    // 5. Filtrer par priorité
    public List<Ticket> filterByPriority(Priority priority) {
        return ticketRepository.getTickets()
                .stream()
                .filter(t -> t.getPriority() == priority)
                .collect(Collectors.toList());
    }

    // 6. Assigner un ticket à un technicien
    public boolean assignTicket(String title, String technicien) {
        Optional<Ticket> opt = findTicketByTitle(title);
        if (opt.isEmpty()) return false;

        Ticket old = opt.get();
        Ticket updated = new Ticket(
                old.getId(), old.getTitle(), old.getDescription(), old.getPriority(),
                old.getRequester(), old.getService(), old.getOccurredAt(), old.getStatus(),
                old.getOpenedAt(), old.getClosedAt(), old.getResolvedAt(),
                technicien, LocalDateTime.now(), old.getCreatedAt(), LocalDateTime.now()
        );
        ticketRepository.deleteTicket(old);
        ticketRepository.saveTicket(updated);
        return true;
    }

    // 7. Changer le statut d'un ticket
    public boolean changeStatus(String title, TicketStatus newStatus) {
        Optional<Ticket> opt = findTicketByTitle(title);
        if (opt.isEmpty()) return false;

        Ticket old = opt.get();
        LocalDateTime closedAt = (newStatus == TicketStatus.CLOSE) ? LocalDateTime.now() : old.getClosedAt();
        LocalDateTime resolvedAt = (newStatus == TicketStatus.RESOLVE) ? LocalDateTime.now() : old.getResolvedAt();

        Ticket updated = new Ticket(
                old.getId(), old.getTitle(), old.getDescription(), old.getPriority(),
                old.getRequester(), old.getService(), old.getOccurredAt(), newStatus,
                old.getOpenedAt(), closedAt, resolvedAt,
                old.getAssignedTo(), old.getAssignedAt(), old.getCreatedAt(), LocalDateTime.now()
        );
        ticketRepository.deleteTicket(old);
        ticketRepository.saveTicket(updated);
        return true;
    }

    // 8. Statistiques
    public void printStatistics() {
        Set<Ticket> tickets = ticketRepository.getTickets();
        long total = tickets.size();
        long open = tickets.stream().filter(t -> t.getStatus() == TicketStatus.OPEN).count();
        long inProgress = tickets.stream().filter(t -> t.getStatus() == TicketStatus.IN_PROGRESS).count();
        long resolved = tickets.stream().filter(t -> t.getStatus() == TicketStatus.RESOLVE).count();
        long closed = tickets.stream().filter(t -> t.getStatus() == TicketStatus.CLOSE).count();
        long high = tickets.stream().filter(t -> t.getPriority() == Priority.HIGH).count();
        long medium = tickets.stream().filter(t -> t.getPriority() == Priority.MEDIUM).count();
        long low = tickets.stream().filter(t -> t.getPriority() == Priority.LOW).count();

        System.out.println("\n======= STATISTIQUES =======");
        System.out.println("Total tickets     : " + total);
        System.out.println("--- Par statut ---");
        System.out.println("  OPEN            : " + open);
        System.out.println("  IN_PROGRESS     : " + inProgress);
        System.out.println("  RESOLVE         : " + resolved);
        System.out.println("  CLOSE           : " + closed);
        System.out.println("--- Par priorité ---");
        System.out.println("  HIGH            : " + high);
        System.out.println("  MEDIUM          : " + medium);
        System.out.println("  LOW             : " + low);
        System.out.println("============================");
    }

    // 9. Importer depuis CSV
    public void importFromCSV() {
        Set<Ticket> tickets = ticketRepository.getTickets();
        System.out.println(tickets.size() + " ticket(s) chargé(s) depuis le CSV.");
    }

    // 10. Exporter vers CSV
    public void exportToCSV() {
        ticketRepository.getTickets().forEach(ticketRepository::saveTicket);
        System.out.println("Tickets exportés dans le fichier CSV.");
    }

    private String formatTicket(Ticket t) {
        return "-------------------------------\n" +
               "  ID        : " + t.getId() + "\n" +
               "  Titre     : " + t.getTitle() + "\n" +
               "  Priorité  : " + t.getPriority() + "\n" +
               "  Statut    : " + t.getStatus() + "\n" +
               "  Demandeur : " + t.getRequester() + "\n" +
               "  Service   : " + t.getService() + "\n" +
               "  Assigné à : " + (t.getAssignedTo() == null || t.getAssignedTo().isBlank() ? "Non assigné" : t.getAssignedTo());
    }
    // Export vers Excel
    public void exportToExcel() {
        ExcelTicketRepository excelRepo = new ExcelTicketRepository();
        excelRepo.saveTickets(ticketRepository.getTickets());
    }
}
