package com.canteen.util;

/**
 * @Auther:BigData-aw
 * @ClassName:DBUtilTest
 * @功能描述:
 * @Version:1.0
 */
import java.sql.*;

public class DBUtilTest {
    public static void main(String[] args) {
        String sql = "SELECT 1 AS test, NOW() AS now;";
        try (Connection conn = DBUtil.getConn();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                System.out.println("✅ 数据库连接成功！");
                System.out.println("测试值： " + rs.getInt("test"));
                System.out.println("当前时间： " + rs.getTimestamp("now"));
            }
        } catch (Exception e) {
            System.out.println("❌ 连接失败：");
            e.printStackTrace();
        }
    }
}