package com.compuwork.hr;

import com.compuwork.hr.ui.ConsoleUI;

/**
 * Clase principal del Sistema de Gestión de Recursos Humanos CompuWork.
 * Punto de entrada de la aplicación que inicializa la interfaz de usuario.
 */
public class CompuWorkHRApplication {
    
    /**
     * Método principal que inicia la aplicación
     */
    public static void main(String[] args) {
        System.out.println("Iniciando CompuWork HR Management System...");
        
        try {
            ConsoleUI ui = new ConsoleUI();
            ui.start();
        } catch (Exception e) {
            System.err.println("Error fatal al iniciar la aplicación: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
        
        System.out.println("Aplicación finalizada.");
    }
}