package com.pack1;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class JdbcApp16 
{
	static String driver = "oracle.jdbc.OracleDriver";
	static String dburl = "jdbc:oracle:thin:@localhost:1521:FREE";
	static String dbuser = "c##*********";
	static String dbpwd = "*******";
	
	static Scanner sc = new Scanner(System.in);
	String sqlQury1 = "select FOOD_ID, FOOD_NAME, PRICE from food order by  food_id";
	String sqlQury2  = "insert into orders values(?,?,?,?)";
	String sqlQuery3 = "select * from orders order by order_id desc";
	static int order_id = 1001; 
	
	Connection getConn()
	{
		Connection conn=null;
		try
		{
			Class.forName(driver);
			System.out.println();
			conn = DriverManager.getConnection(dburl, dbuser, dbpwd);
//			System.out.println("------Connection Created------");
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		
		return conn;
	}
	void displayFood()
	{
		try 
		{
			Connection	conn = getConn();
			PreparedStatement	pstmt = conn.prepareStatement(sqlQury1);
			ResultSet	rs = pstmt.executeQuery();
			while(rs.next())
			{
				System.out.println("          "+rs.getInt("FOOD_ID")+" "+rs.getString("FOOD_NAME")+" "+rs.getString("PRICE")+" rs");
			}
			System.out.println();
			pstmt.close();
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
	}
	void orderDetails(int food_id,int quantity)
	{
		try 
		{
			Connection	conn = getConn();
			conn.setAutoCommit(false);
			
			PreparedStatement	pstmt1 = conn.prepareStatement("select Food_Name ,PRICE from food where  FOOD_ID=?");
			pstmt1.setInt(1, food_id);
			ResultSet rs = pstmt1.executeQuery();
			if(rs.next())
			{
				
//				System.out.println(rs.getInt("PRICE"));
				double price = rs.getDouble("PRICE");
				double total_price = price * quantity ;
				
				System.out.println("You Have Order " + rs.getString("FOOD_NAME")+ " with quantity of " + quantity+ " your Total Bill is " + String.format("%.2f", total_price) + " rs");
//				System.out.println("");
				
				PreparedStatement	pstmt2 = conn.prepareStatement(sqlQury2);
				
				pstmt2.setInt(1,order_id);
				pstmt2.setInt(2, food_id);
				pstmt2.setInt(3, quantity);
				pstmt2.setDouble(4, total_price);
				int rowCount1 = pstmt2.executeUpdate();
				if(rowCount1 == 0)
				{
					System.out.println("Something went Wrong . Please Check Your Crendetial Correctly ");
					conn.rollback();
				}
				else
				{
					System.out.println("Your Order Got Placed, please Wait ");
					conn.commit();
					order_id++;
					pstmt2.close();
				}
			}
			else
			{
				System.out.println("Wrong Food Id . Please Enter the right Order Id for Ording the Food ");
			}
			 
			pstmt1.close();
			
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
	}
	void displayAllOrders()
	{
		try
		{
			Connection	conn = getConn();
			PreparedStatement  pstmt3 = conn.prepareStatement(sqlQuery3);
			ResultSet rs3 = pstmt3.executeQuery();
			while(rs3.next())
			{
				System.out.println(" "+rs3.getInt("ORDER_ID")+" "+rs3.getInt("FOOD_ID")+" "+rs3.getInt("QUANTITY")+" "+rs3.getDouble("TOTAL_PRICE")+" rs");
			}
			pstmt3.close();
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
	}
	void initializeOrderId()
	{
	    try
	    {
	        Connection conn = getConn();
	        PreparedStatement pstmt = conn.prepareStatement("Select NVL(MAX(ORDER_ID), 1000) + 1 FROM orders");
	        ResultSet rs = pstmt.executeQuery();
	        if(rs.next())
	        {
	            order_id = rs.getInt(1);
	        }

	        rs.close();
	        pstmt.close();
	        conn.close();
	    }
	    catch(Exception e)
	    {
	        e.printStackTrace();
	    }
	}
	public static void main(String[] args) 
	{
		JdbcApp16	obj = new JdbcApp16();
		
		System.out.println("--------------------------------------------");
		System.out.println("---------@Welcome to Our Shop@--------");
		while(true)
		{
			obj.initializeOrderId();
			
			System.out.println("    ### -> Here Is Our Menu <- ###");
			obj.displayFood();
			System.out.println("Enter the food_id to Order the Food ");
			int food_id = Integer.parseInt(sc.nextLine());
			System.out.println("Enter the Food Qunatity for Your Order");
			int qunatity  = Integer.parseInt(sc.nextLine());
			if(qunatity>0)
			{
				obj.orderDetails(food_id, qunatity);
//				System.out.println("Would YOu Like to Order something Else -> ?");
			}
			else
			{
				System.out.println("Enter the valid Qunatity More Than Zero (Quantity > 0)");
			}

			System.out.println("Would  you Like TO Continue Ordeing[Y/N]");
			char choice1 = sc.nextLine().charAt(0);			
			switch(choice1)
	        {
	            case 'Y', 'y':
	            {
	                continue;
	            }
	            case 'N', 'n':
	            {
//	                System.out.println("--- Thank You For Visiting Our Shop ---");
	                System.out.println("Do You want to view the All Orders [Y/N]");
	    			char choice2  = sc.nextLine().charAt(0);
	    			switch(choice2)
	    			{
	    				case 'Y','y':
	    				{
	    					obj.displayAllOrders();
	    					break;
	    				}
	    				case 'N','n':
	    				{
	    					System.out.println("--- Thank YOu For Visiting Our Shop ---");
	    					System.out.println("--------------------------------------------");
	    					System.exit(0);
	    					break;
	    				}
	    				default:
	    				{
	    					System.out.println("Invalid Choice");
	    					break;
	    				}
	    			}
	                System.exit(0);
	                break;
	            }
	            default:
	            {
	                System.out.println("Invalid Choice");
	                break;
	            }
	        }
		}
		
	}
}
