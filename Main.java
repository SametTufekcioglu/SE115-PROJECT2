import java.io.*;
import java.util.*;

public class Main {
    static final int MONTHS = 12;
    static final int DAYS = 28;
    static final int COMMS = 5;
    static String[] commodities = {"Gold", "Oil", "Silver", "Wheat", "Copper"};
    static String[] months = {"January","February","March","April","May","June",
                              "July","August","September","October","November","December"};

    private static int[][][] profitData = new int[MONTHS][DAYS][COMMS];


    private static int getCommodityIndex(String commodity) {
        for (int i = 0; i < commodities.length; i++) {
            if (commodities[i].equals(commodity)) {
                return i;
            }
        }
        return -1;
    }

    private static boolean isValidMonth(int month) {
        return month >= 0 && month < MONTHS;
    }

    private static boolean isValidDay(int day) {
        return day >= 1 && day <= DAYS;
    }

    public static void loadData() {
        for (int month = 0; month < MONTHS; month++) {
            String filename = "Data_Files/" + months[month] + ".txt";
            try {
                FileReader fr = new FileReader(filename);
                char[] buffer = new char[20000];
                int length = fr.read(buffer);
                fr.close();

                String content = new String(buffer, 0, length);
                String[] lines = content.split("\\r?\\n");

                for (int i = 0; i < lines.length; i++) {
                    String line = lines[i].trim();
                    if (line.length() > 0 && !line.startsWith("Day")) {
                        String[] parts = line.split(",");
                        if (parts.length == 3) {
                            try {
                                int day = Integer.parseInt(parts[0].trim());
                                String commodity = parts[1].trim();
                                int profit = Integer.parseInt(parts[2].trim());

                                int commodityIndex = getCommodityIndex(commodity);
                                if (commodityIndex != -1 && day >= 1 && day <= DAYS) {
                                    profitData[month][day - 1][commodityIndex] = profit;
                                }
                            } catch (NumberFormatException e) {
                                // Skipping invalid lines
                            }
                        }
                    }
                }
            } catch (Exception e) {
                // Skip file if it cannot be read
            }
        }
    }


    public static String mostProfitableCommodityInMonth(int month) {
        if (!isValidMonth(month)) {
            return "INVALID_MONTH";
        }

        int[] totals = new int[COMMS];
        for (int day = 0; day < DAYS; day++) {
            for (int c = 0; c < COMMS; c++) {
                totals[c] += profitData[month][day][c];
            }
        }

        int maxIndex = 0;
        for (int i = 1; i < COMMS; i++) {
            if (totals[i] > totals[maxIndex]) {
                maxIndex = i;
            }
        }

        return commodities[maxIndex] + " " + totals[maxIndex];
    }

    public static int totalProfitOnDay(int month, int day) {
        if (!isValidMonth(month) || !isValidDay(day)) {
            return -99999;
        }

        int total = 0;
        for (int c = 0; c < COMMS; c++) {
            total += profitData[month][day - 1][c];
        }
        return total;
    }

    public static int commodityProfitInRange(String commodity, int from, int to) {
        int commodityIndex = getCommodityIndex(commodity);
        if (commodityIndex == -1 || !isValidDay(from) || !isValidDay(to) || from > to) {
            return -99999;
        }

        int total = 0;
        for (int month = 0; month < MONTHS; month++) {
            for (int day = from - 1; day < to; day++) {
                total += profitData[month][day][commodityIndex];
            }
        }
        return total;
    }

    public static int bestDayOfMonth(int month) {
        if (!isValidMonth(month)) {
            return -1;
        }

        int bestDay = 1;
        int maxProfit = 0;

        for (int day = 0; day < DAYS; day++) {
            int dailyTotal = 0;
            for (int c = 0; c < COMMS; c++) {
                dailyTotal += profitData[month][day][c];
            }
            if (day == 0 || dailyTotal > maxProfit) {
                maxProfit = dailyTotal;
                bestDay = day + 1;
            }
        }

        return bestDay;
    }

    public static String bestMonthForCommodity(String comm) {
        int commodityIndex = getCommodityIndex(comm);
        if (commodityIndex == -1) {
            return "INVALID_COMMODITY";
        }

        int bestMonth = 0;
        int maxProfit = 0;

        for (int month = 0; month < MONTHS; month++) {
            int monthTotal = 0;
            for (int day = 0; day < DAYS; day++) {
                monthTotal += profitData[month][day][commodityIndex];
            }
            if (month == 0 || monthTotal > maxProfit) {
                maxProfit = monthTotal;
                bestMonth = month;
            }
        }

        return months[bestMonth];
    }

    public static int consecutiveLossDays(String comm) {
        int commodityIndex = getCommodityIndex(comm);
        if (commodityIndex == -1) {
            return -1;
        }

        int maxStreak = 0;
        int currentStreak = 0;

        for (int month = 0; month < MONTHS; month++) {
            for (int day = 0; day < DAYS; day++) {
                if (profitData[month][day][commodityIndex] < 0) {
                    currentStreak++;
                    if (currentStreak > maxStreak) {
                        maxStreak = currentStreak;
                    }
                } else {
                    currentStreak = 0;
                }
            }
        }

        return maxStreak;
    }

    public static int daysAboveThreshold(String comm, int threshold) {
        int commodityIndex = getCommodityIndex(comm);
        if (commodityIndex == -1) {
            return -1;
        }

        int count = 0;
        for (int month = 0; month < MONTHS; month++) {
            for (int day = 0; day < DAYS; day++) {
                if (profitData[month][day][commodityIndex] > threshold) {
                    count++;
                }
            }
        }

        return count;
    }

    public static int biggestDailySwing(int month) {
        if (!isValidMonth(month)) {
            return -99999;
        }

        int maxSwing = 0;

        for (int day = 0; day < DAYS - 1; day++) {
            int today = 0;
            int tomorrow = 0;

            for (int c = 0; c < COMMS; c++) {
                today += profitData[month][day][c];
                tomorrow += profitData[month][day + 1][c];
            }

            int swing = today - tomorrow;
            if (swing < 0) {
                swing = -swing;
            }

            if (swing > maxSwing) {
                maxSwing = swing;
            }
        }

        return maxSwing;
    }

    public static String compareTwoCommodities(String c1, String c2) {
        int index1 = getCommodityIndex(c1);
        int index2 = getCommodityIndex(c2);

        if (index1 == -1 || index2 == -1) {
            return "INVALID_COMMODITY";
        }

        int total1 = 0;
        int total2 = 0;

        for (int month = 0; month < MONTHS; month++) {
            for (int day = 0; day < DAYS; day++) {
                total1 += profitData[month][day][index1];
                total2 += profitData[month][day][index2];
            }
        }

        if (total1 > total2) {
            return c1 + " is better by " + (total1 - total2);
        } else if (total2 > total1) {
            return c2 + " is better by " + (total2 - total1);
        } else {
            return "Equal";
        }
    }

    public static String bestWeekOfMonth(int month) {
        if (!isValidMonth(month)) {
            return "INVALID_MONTH";
        }

        int[] weekTotals = new int[4];

        for (int week = 0; week < 4; week++) {
            int startDay = week * 7;
            int endDay = startDay + 7;

            for (int day = startDay; day < endDay; day++) {
                for (int c = 0; c < COMMS; c++) {
                    weekTotals[week] += profitData[month][day][c];
                }
            }
        }

        int bestWeek = 0;
        for (int i = 1; i < 4; i++) {
            if (weekTotals[i] > weekTotals[bestWeek]) {
                bestWeek = i;
            }
        }

        return "Week " + (bestWeek + 1);
    }

    public static void main(String[] args) {
        loadData();
        System.out.println("Data loaded – ready for queries");
    }
}