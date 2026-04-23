package dhi.ticket;

import dhi.ticket.service.TicketService;
import dhi.ticket.model.Priority;
import dhi.ticket.model.Ticket;
import dhi.ticket.model.TicketStatus;
import dhi.ticket.repository.InMemoryTicketRepository;
import org.junit.jupiter.api.Test;


import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class TicketServiceTest {


    @Test
    public void openValidTicket() {

        TicketService ticketService = new TicketService(new InMemoryTicketRepository());

        ticketService.openTicket(
                "Imprimante en panne",
                "L'imprimante n'imprime plus",
                Priority.HIGH,
                "M Conclusion",
                "Service RH",
                LocalDateTime.of(2026, 4, 1, 12, 30)
        );

        Ticket ticket = ticketService.findTicketByTitle("Imprimante en panne")
                .orElseThrow(() -> new AssertionError("Ticket non trouvé"));

        assertEquals(TicketStatus.OPEN, ticket.getStatus());
        assertEquals(Priority.HIGH, ticket.getPriority());
    }


    @Test
    public void openInvalidTicketOccurredAt() {

        TicketService ticketService = new TicketService(new InMemoryTicketRepository());

        assertThrows(
                IllegalArgumentException.class,
                () -> ticketService.openTicket(
                        "Imprimante en panne",
                        "L'imprimante n'imprime plus",
                        Priority.HIGH,
                        "M Conclusion",
                        "Service RH",
                        LocalDateTime.now().plusDays(1)
                ));


    }


}