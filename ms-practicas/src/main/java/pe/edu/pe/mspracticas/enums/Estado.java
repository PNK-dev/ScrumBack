package pe.edu.pe.mspracticas.enums;

public enum Estado {
    INACTIVO(0), ACTIVO(1);
    private final int code;
    
    Estado(int code) { this.code = code; }
    public int getCode() { return code; }

    public static Estado fromCode(Integer code) {
        if (code == null) return null;
        for (Estado e : values()) if (e.code == code) return e;
        throw new IllegalArgumentException("Invalid Estado code: " + code);
    }
}