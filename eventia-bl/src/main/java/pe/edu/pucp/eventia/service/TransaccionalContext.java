package pe.edu.pucp.eventia.service;

import pe.edu.pucp.eventia.DBManager.DBManager;

import java.sql.Connection;
import java.sql.SQLException;

public class TransaccionalContext {
    private Connection conexion;
    public void iniciarTransaccion()throws SQLException{
        conexion= DBManager.getInstance().getConnection();
        if (conexion == null) {
            throw new SQLException("No hay conexion con la base de datos.");
        }
        conexion.setAutoCommit(false);
    }

    public void confirmarTransaccion()throws SQLException{
        if(conexion!=null){
            conexion.commit();
        }
    }

    public void deshacerTransaccion(){
        try{
            if(conexion!=null) conexion.rollback();
        }catch (SQLException e){
            System.err.println("Error al deshacer la transaccion");
        }
    }

    public void cerrarConexion(){
        try{
            if(conexion!=null){
                conexion.setAutoCommit(true);
                conexion.close();
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    public Connection getConexion(){
        return conexion;
    }
}

