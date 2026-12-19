package poly.edu;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import poly.edu.entity.Booking;
import poly.edu.entity.BookingDetail;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
class CareerPathBookingTests {
 @Test void totalUsesSnapshotPrice() {
   Booking b=new Booking(); BookingDetail d=new BookingDetail(); d.setPrice(new BigDecimal("199000.00")); b.getDetails().add(d);
   assertEquals(new BigDecimal("199000.00"),b.getTotal());
 }
 @Test void passwordIsNotPlainText(){var e=new BCryptPasswordEncoder();String hash=e.encode("test-pass-123");assertNotEquals("test-pass-123",hash);assertTrue(e.matches("test-pass-123",hash));}
}
