public class MapGrid {
    public static void showGrid(int plants) {
        System.out.println("\n🌿 PLANT ARRANGEMENT GRID 🌿");
        System.out.println("Each 'X' represents a plant");
        System.out.println("=".repeat(30));
        
        int plantsToShow = Math.min(plants, 50);
        for (int i = 0; i < plantsToShow; i++) {
            System.out.print("X ");
            if ((i + 1) % 10 == 0) System.out.println();
        }
        System.out.println("\nTotal plants displayed: " + plantsToShow + " of " + plants);
    }
    
    public static void showGridWithCoordinates(double area, double spacing) {
        System.out.println("\n🎯 ENHANCED FIELD GRID WITH COORDINATES 🎯");
        System.out.println("Field Area: " + area + " m² | Spacing: " + spacing + " m²");
        System.out.println("=".repeat(40));
        
        int plantsPerRow = (int) Math.sqrt(area / spacing);
        plantsPerRow = Math.min(plantsPerRow, 8);
        
        for (int row = 0; row < plantsPerRow; row++) {
            for (int col = 0; col < plantsPerRow; col++) {
                System.out.printf("[%d,%d] ", row + 1, col + 1);
            }
            System.out.println();
        }
    }
}