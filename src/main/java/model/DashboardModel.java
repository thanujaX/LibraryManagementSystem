package model;

import Util.HibernateUtil;
import org.hibernate.Session;
import java.time.LocalDate;

public class DashboardModel {
    public long[] getCounts() {
        try (Session session = HibernateUtil.getSession()) {
            Long books = session.createQuery("select sum(b.quantity) from Book b", Long.class).getSingleResult();
            long members = session.createQuery("select count(m) from Member m", Long.class).getSingleResult();
            long borrowed = session.createQuery("select count(i) from IssuedBook i where i.status = 'ISSUED'", Long.class).getSingleResult();
            long overdue = session.createQuery("select count(i) from IssuedBook i where i.status = 'ISSUED' and i.dueDate < :today", Long.class).setParameter("today", LocalDate.now()).getSingleResult();
            return new long[]{books == null ? 0 : books, members, borrowed, overdue};
        }
    }
}
