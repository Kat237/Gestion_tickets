package dhi.tichet.service;


import dhi.ticket.model.Ticket;
import java.util.ArrayList;
import java.util.List;


public class TicketService {
    private final List<Ticket> tickets = new ArrayList<>();

    public void createTicket(Ticket t){
        tickets.add(t);
    }
    public List<Ticket> getALLTickets(){
        return tickets;
    }

}