import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Scanner;

public class TransactionBanking {

    public void sendMoney(){
        Connection conn = null;
        try (
            // B1 Mo ket noi
            conn = DBConnection.openConnection();
        ){
//            Bat dau Transaction
            conn.setAutoCommit(false);
//            conn.setTransactionIsolation(); chọn từ 1 đến 4
//            Trừ tiền A
            PreparedStatement pre = conn.prepareStatement("UPDATE Account SET  balance = balance + ? WHERE  serial_account = ? ");
            pre.setBigDecimal(1, BigDecimal.valueOf(100));
            pre.setString(2,"0001122333");
            int count1 = pre.executeUpdate();
            pre = conn.prepareStatement("UPDATE Account SET  balance = balance - ? WHERE  serial_account = ? ");
            pre.setBigDecimal(1, BigDecimal.valueOf(100));
            pre.setString(2,"999999999");
            if (count1 <= 0){
                conn.rollback();
            }else {
                conn.commit();
            }
        }catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
