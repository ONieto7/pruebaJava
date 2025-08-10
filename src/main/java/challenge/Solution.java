package challenge;

import challenge.pojo.ProductSales;
import challenge.pojo.ProductStock;

import java.util.*;
import java.util.Map.Entry;

public class Solution {

    public static List<Long> sortProductsByScores(
            ScoreCalculator scoreCalculator,
            List<ProductStock> productsStockInformation,
            List<ProductSales> productsVentasInformation) {

        Map<Long, Long> stockMap = StockMapper.mapStock(productsStockInformation);
        Map<Long, Double> ventasMap = SalesMapper.mapSales(productsVentasInformation);

        Map<Long, Double> puntajeMap = scoreCalculator.calculateScores(stockMap, ventasMap);

        return ProductSorter.sortByScore(stockMap, puntajeMap);
    }
}

interface ScoreCalculator {
    Map<Long, Double> calculateScores(Map<Long, Long> stockMap, Map<Long, Double> ventasMap);
}

class WeightedScoreCalculator implements ScoreCalculator {

    private final int stockWeight;
    private final int ventasWeight;

    public WeightedScoreCalculator(int stockWeight, int ventasWeight) {
        this.stockWeight = stockWeight;
        this.ventasWeight = ventasWeight;
    }

    @Override
    public Map<Long, Double> calculateScores(Map<Long, Long> stockMap, Map<Long, Double> ventasMap) {
        long maxStock = stockMap.values().stream().max(Long::compareTo).orElse(1L);
        double maxVentas = ventasMap.values().stream().max(Double::compareTo).orElse(1.0);

        Set<Long> allProductIds = new HashSet<>();
        allProductIds.addAll(stockMap.keySet());
        allProductIds.addAll(ventasMap.keySet());

        Map<Long, Double> puntajeMap = new HashMap<>();
        for (Long productId : allProductIds) {
            double normalizedStock = stockMap.getOrDefault(productId, 0L) / (double) maxStock;
            double normalizedVentas = ventasMap.getOrDefault(productId, 0.0) / maxVentas;
            double puntaje = (normalizedStock * (stockWeight / 100.0))
                           + (normalizedVentas * (ventasWeight / 100.0));
            puntajeMap.put(productId, puntaje);
        }
        return puntajeMap;
    }
}

class StockMapper {
    public static Map<Long, Long> mapStock(List<ProductStock> productsStockInformation) {
        Map<Long, Long> stockMap = new HashMap<>();
        for (ProductStock productStock : productsStockInformation) {
            stockMap.put(productStock.getProductId(), productStock.getAvailableStock());
        }
        return stockMap;
    }
}

class SalesMapper {
    public static Map<Long, Double> mapSales(List<ProductSales> productsVentasInformation) {
        Map<Long, Double> ventasMap = new HashMap<>();
        for (ProductSales productVentas : productsVentasInformation) {
            ventasMap.put(productVentas.getProductId(), productVentas.getSalesAmount());
        }
        return ventasMap;
    }
}

class ProductSorter {
    public static List<Long> sortByScore(Map<Long, Long> stockMap, Map<Long, Double> puntajeMap) {
        List<Entry<Long, Double>> entries = new ArrayList<>(puntajeMap.entrySet());

        entries.sort((e1, e2) -> {
            int puntajeOrden = Double.compare(e2.getValue(), e1.getValue());
            if (puntajeOrden != 0) return puntajeOrden;

            long stock1 = stockMap.getOrDefault(e1.getKey(), 0L);
            long stock2 = stockMap.getOrDefault(e2.getKey(), 0L);
            int stockOrden = Long.compare(stock2, stock1);
            if (stockOrden != 0) return stockOrden;

            return Long.compare(e1.getKey(), e2.getKey());
        });

        List<Long> idsOrdenados = new ArrayList<>();
        for (Entry<Long, Double> entry : entries) {
            idsOrdenados.add(entry.getKey());
        }
        return idsOrdenados;
    }
}


