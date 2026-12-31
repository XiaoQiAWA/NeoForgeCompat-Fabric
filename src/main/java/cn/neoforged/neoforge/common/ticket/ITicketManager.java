package cn.neoforged.neoforge.common.ticket;

public interface ITicketManager<T> {
    void add(SimpleTicket<T> ticket);

    void remove(SimpleTicket<T> ticket);
}
