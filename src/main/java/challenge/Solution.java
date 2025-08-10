package challenge;

import challenge.pojo.ProductSales;
import challenge.pojo.ProductStock;

import java.util.*;
import java.util.Map.Entry;

public class Solution {

    public static List<Long> sortProductsByScores(int stockWeight, int ventasWeight,
            List<ProductStock> productsStockInformation, List<ProductSales> productsVentasInformation) {

        // Mapas de stock y ventas
        Map<Long, Long> stockMap = new HashMap<>();
        for (ProductStock productStock : productsStockInformation) {
            stockMap.put(productStock.getProductId(), productStock.getAvailableStock());
        }

        Map<Long, Double> ventasMap = new HashMap<>();
        for (ProductSales productVentas : productsVentasInformation) {
            ventasMap.put(productVentas.getProductId(), productVentas.getSalesAmount());
        }

        // Normalización de valores maximos
        long maxStock = stockMap.values().stream().max(Long::compareTo).orElse(1L);
        double maxVentas = ventasMap.values().stream().max(Double::compareTo).orElse(1.0);

        Map<Long, Double> puntajeMap = new HashMap<>();

        // Unir todos los IDs
        Set<Long> allProductIds = new HashSet<>();
        allProductIds.addAll(stockMap.keySet());
        allProductIds.addAll(ventasMap.keySet());

        // Calcular puntaje para cada producto
        for (Long productId : allProductIds) {
            double normalizedStock = stockMap.getOrDefault(productId, 0L) / (double) maxStock;
            double normalizedVentas = ventasMap.getOrDefault(productId, 0.0) / maxVentas;
            double puntaje = (normalizedStock * (stockWeight / 100.0))
                           + (normalizedVentas * (ventasWeight / 100.0));
            puntajeMap.put(productId, puntaje);
        }

        // Ordenación de productos por puntaje, stock y ID
        List<Entry<Long, Double>> entries = new ArrayList<>(puntajeMap.entrySet());
        entries.sort((e1, e2) -> {

            int puntajeOrden = Double.compare(e2.getValue(), e1.getValue());
            if (puntajeOrden != 0) 
            return puntajeOrden;

            // Desempatar por stock descendente
            long stock1 = stockMap.getOrDefault(e1.getKey(), 0L);
            long stock2 = stockMap.getOrDefault(e2.getKey(), 0L);
            int stockOrden = Long.compare(stock2, stock1);
            if (stockOrden != 0) 
            return stockOrden;
            
            // Finalmente por ID ascendente
            return Long.compare(e1.getKey(), e2.getKey());
        });

        // Devolver lista de IDs ordenados
        Long[] idsOrdenados = new Long[entries.size()];
        for (int i = 0; i < entries.size(); i++) {
            idsOrdenados[i] = entries.get(i).getKey();
        }
        return Arrays.asList(idsOrdenados);
    }
}

