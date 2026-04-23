package dhi;

import dhi.ticket.model.Priority;
import dhi.ticket.model.TicketStatus;
import dhi.ticket.service.TicketService;
import dhi.ticket.model.Ticket;
import dhi.ticket.repository.CSVTicketRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        TicketService manager = new TicketService(new CSVTicketRepository());
        Scanner scanner = new Scanner(System.in);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        boolean running = true;

        while (running) {
            System.out.println("\n========== GESTION DES TICKETS ==========");
            System.out.println("1.  Créer un ticket");
            System.out.println("2.  Lister tous les tickets");
            System.out.println("3.  Rechercher un ticket par titre");
            System.out.println("4.  Filtrer par statut");
            System.out.println("5.  Filtrer par priorité");
            System.out.println("6.  Assigner un ticket à un technicien");
            System.out.println("7.  Changer le statut d'un ticket");
            System.out.println("8.  Statistiques");
            System.out.println("9.  Importer depuis CSV");
            System.out.println("10. Exporter vers CSV");
            System.out.println("11. Exporter vers Excel");
            System.out.println("0.  Quitter");
            System.out.print("Votre choix : ");
            String choix = scanner.nextLine().trim();

            switch (choix) {

                case "1" -> {
                    System.out.println("\n--- Création d'un ticket ---");
                    System.out.print("Titre : ");
                    String title = scanner.nextLine().trim();
                    System.out.print("Description : ");
                    String description = scanner.nextLine().trim();
                    System.out.print("Priorité (LOW / MEDIUM / HIGH) : ");
                    Priority priority;
                    try {
                        priority = Priority.valueOf(scanner.nextLine().trim().toUpperCase());
                    } catch (IllegalArgumentException e) {
                        System.out.println(" Priorité invalide.");
                        break;
                    }
                    System.out.print("Demandeur : ");
                    String requester = scanner.nextLine().trim();
                    System.out.print("Service : ");
                    String service = scanner.nextLine().trim();
                    System.out.print("Date incident (dd/MM/yyyy HH:mm) : ");
                    try {
                        LocalDateTime occurredAt = LocalDateTime.parse(scanner.nextLine().trim(), fmt);
                        manager.openTicket(title, description, priority, requester, service, occurredAt);
                        System.out.println(" Ticket créé avec succès !");
                    } catch (DateTimeParseException e) {
                        System.out.println(" Format de date invalide.");
                    } catch (IllegalArgumentException e) {
                        System.out.println(" Erreur : " + e.getMessage());
                    }
                }

                case "2" -> {
                    System.out.println("\n--- Liste des tickets ---");
                    manager.presentAllTickets();
                }

                case "3" -> {
                    System.out.print("\nTitre recherché : ");
                    String titre = scanner.nextLine().trim();
                    Optional<Ticket> opt = manager.findTicketByTitle(titre);
                    if (opt.isPresent()) {
                        Ticket t = opt.get();
                        System.out.println("✅ Ticket trouvé :");
                        System.out.println("  Titre       : " + t.getTitle());
                        System.out.println("  Description : " + t.getDescription());
                        System.out.println("  Priorité    : " + t.getPriority());
                        System.out.println("  Statut      : " + t.getStatus());
                        System.out.println("  Demandeur   : " + t.getRequester());
                        System.out.println("  Service     : " + t.getService());
                        System.out.println("  Assigné à   : " + (t.getAssignedTo() == null || t.getAssignedTo().isBlank() ? "Non assigné" : t.getAssignedTo()));
                    } else {
                        System.out.println("Aucun ticket trouvé.");
                    }
                }

                case "4" -> {
                    System.out.print("\nStatut (OPEN / IN_PROGRESS / RESOLVE / CLOSE) : ");
                    try {
                        TicketStatus status = TicketStatus.valueOf(scanner.nextLine().trim().toUpperCase());
                        List<Ticket> results = manager.filterByStatus(status);
                        if (results.isEmpty()) {
                            System.out.println("Aucun ticket avec ce statut.");
                        } else {
                            results.forEach(t -> System.out.println("  - " + t.getTitle() + " | " + t.getPriority()));
                        }
                    } catch (IllegalArgumentException e) {
                        System.out.println(" Statut invalide.");
                    }
                }

                case "5" -> {
                    System.out.print("\nPriorité (LOW / MEDIUM / HIGH) : ");
                    try {
                        Priority priority = Priority.valueOf(scanner.nextLine().trim().toUpperCase());
                        List<Ticket> results = manager.filterByPriority(priority);
                        if (results.isEmpty()) {
                            System.out.println("Aucun ticket avec cette priorité.");
                        } else {
                            results.forEach(t -> System.out.println("  - " + t.getTitle() + " | " + t.getStatus()));
                        }
                    } catch (IllegalArgumentException e) {
                        System.out.println(" Priorité invalide.");
                    }
                }

                case "6" -> {
                    System.out.print("\nTitre du ticket à assigner : ");
                    String titre = scanner.nextLine().trim();
                    System.out.print("Nom du technicien : ");
                    String tech = scanner.nextLine().trim();
                    boolean ok = manager.assignTicket(titre, tech);
                    System.out.println(ok ? "✅ Ticket assigné à " + tech : " Ticket introuvable.");
                }

                case "7" -> {
                    System.out.print("\nTitre du ticket : ");
                    String titre = scanner.nextLine().trim();
                    System.out.print("Nouveau statut (OPEN / IN_PROGRESS / RESOLVE / CLOSE) : ");
                    try {
                        TicketStatus status = TicketStatus.valueOf(scanner.nextLine().trim().toUpperCase());
                        boolean ok = manager.changeStatus(titre, status);
                        System.out.println(ok ? "✅ Statut mis à jour." : " Ticket introuvable.");
                    } catch (IllegalArgumentException e) {
                        System.out.println(" Statut invalide.");
                    }
                }

                case "8" -> manager.printStatistics();

                case "9" -> {
                    manager.importFromCSV();
                }

                case "10" -> {
                    manager.exportToCSV();

                }

                case "11" -> {
                    manager.exportToExcel();
                }

                case "0" -> {
                    System.out.println("Au revoir !");
                    running = false;
                }

                default -> System.out.println("❌ Choix invalide.");
            }
        }
        scanner.close();
    }
}
