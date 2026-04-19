package dhi.tichet.service;


import dhi.ticket.model.Ticket;
import dhi.ticket.repository.TicketRepository;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;


public class TicketService {
    private final List<Ticket> tickets = new ArrayList<>();

    private final TicketRepository repository;

        public TicketService(TicketRepository repository) {
            this.repository = repository;
        }

        public void openTicket(String id ,String title,
                               String description,
                               Priority priority,
                               String requester,
                               String service,
                               LocalDateTime occurredAt) {

            Ticket newTicket = Ticket.openTicket(id , title, description, priority, requester, service, occurredAt);
            repository.saveTicket(newTicket);
        }

        public Optional<Ticket> findTicketByTitle(String query) {

            for (Ticket ticket : repository.getTickets()) {
                if (ticket.getTitle().contains(query))
                    return Optional.of(ticket);
            }

            return Optional.empty();
        }

        public Set<Ticket> findAllByPriority(Priority priority) {

            Set<Ticket> result = new HashSet<>();
            for (Ticket ticket : repository.getTickets()) {
                if (ticket.getPriority() == priority) result.add(ticket);
            }

            return result;
        }

        public void presentAllTickets() {

            for (Ticket ticket : repository.getTickets()) {
                System.out.println(ticket);
            }
        }


    }


