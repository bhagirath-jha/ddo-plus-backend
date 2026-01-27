package com.example.ddo.config;

import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl;
import org.hibernate.engine.jdbc.env.spi.JdbcEnvironment;

/**
 * Custom naming strategy to preserve case-sensitive column names in PostgreSQL.
 * This ensures that columns like "appLang", "createdAt" are not converted to lowercase.
 */
public class CaseSensitiveNamingStrategy extends PhysicalNamingStrategyStandardImpl {

    @Override
    public Identifier toPhysicalColumnName(Identifier name, JdbcEnvironment context) {
        if (name == null) {
            return null;
        }
        
        String text = name.getText();
        if (text == null) {
            return name;
        }
        
        // Check if this is a case-sensitive column that needs to be quoted
        if (isCaseSensitiveColumn(text)) {
            // Return quoted identifier to preserve case
            // Create a new identifier with the same text but quoted
            return Identifier.toIdentifier(text, true); // true = quoted
        }
        
        // For regular columns (email, password, nickname, phone, sort), use default (lowercase)
        return super.toPhysicalColumnName(name, context);
    }

    /**
     * Check if a column name should be treated as case-sensitive.
     * These columns match the database schema which uses quoted identifiers.
     */
    private boolean isCaseSensitiveColumn(String columnName) {
        // Remove any existing quotes for comparison
        String cleanName = columnName.replace("\"", "");
        
        // Check for camelCase or mixed case patterns
        boolean hasMixedCase = !cleanName.equals(cleanName.toLowerCase()) && !cleanName.equals(cleanName.toUpperCase());
        
        // Check for specific patterns that indicate case-sensitive columns
        boolean hasUnderscoreWithMixedCase = cleanName.contains("_") && hasMixedCase;
        boolean startsWithUpperCase = cleanName.length() > 0 && Character.isUpperCase(cleanName.charAt(0));
        boolean hasCamelCase = cleanName.matches(".*[a-z][A-Z].*");
        
        // Known case-sensitive columns
        boolean knownCaseSensitive = cleanName.equals("appLang") ||
               cleanName.equals("resetToken") ||
               cleanName.equals("systemSettings") ||
               cleanName.equals("createdById") ||
               cleanName.equals("updatedById") ||
               cleanName.equals("FK_User_ID") ||
               cleanName.equals("createdAt") ||
               cleanName.equals("updatedAt") ||
               // rolesUsers table columns
               cleanName.equals("userId") ||
               cleanName.equals("roleName") ||
               cleanName.equals("default") ||
               // WTT_Project table columns
               cleanName.equals("FK_WTT_Customer_ID") ||
               cleanName.equals("FK_WTT_BusinessUnit_ID") ||
               cleanName.equals("FK_WTT_PaymentTerm_ID") ||
               cleanName.equals("FK_WTT_Currency_ID") ||
               cleanName.equals("POC_name") ||
               cleanName.equals("POC_email") ||
               cleanName.equals("purchaseOrder") ||
               cleanName.equals("locationCity") ||
               cleanName.equals("locationCountry") ||
               cleanName.equals("projectType") ||
               cleanName.equals("projectStatus") ||
               cleanName.equals("isActive") ||
               cleanName.equals("isDeleted") ||
               cleanName.equals("sowEndDate");
        
        // WTT_Customer table columns
        boolean customerColumns = cleanName.equals("POC_from_sales");
        
        // WTT_BusinessUnit table columns
        boolean businessUnitColumns = cleanName.equals("BU_Owner") ||
                                     cleanName.equals("FK_WTT_Employee_ID") ||
                                     cleanName.equals("FK_WTT_BU_Sponsor_Employee");
        
        // WTT_Currency table columns
        boolean currencyColumns = cleanName.equals("INR_Equivalent");
        
        return knownCaseSensitive || hasCamelCase || (hasUnderscoreWithMixedCase && startsWithUpperCase) ||
               customerColumns || businessUnitColumns || currencyColumns;
    }
}
