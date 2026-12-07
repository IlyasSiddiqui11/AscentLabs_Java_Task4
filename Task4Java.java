import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

public class Task4Java {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            String countInput = readLine(scanner, "Enter the number of roommates: ");
            if (countInput == null) {
                return;
            }

            int roommateCount = 0;
            while (roommateCount <= 0) {
                try {
                    roommateCount = Integer.parseInt(countInput);
                    if (roommateCount <= 0) {
                        System.out.println("Enter a number greater than zero.");
                        countInput = readLine(scanner, "Enter the number of roommates: ");
                        if (countInput == null) {
                            return;
                        }
                    }
                } catch (NumberFormatException exception) {
                    System.out.println("Enter a valid whole number.");
                    countInput = readLine(scanner, "Enter the number of roommates: ");
                    if (countInput == null) {
                        return;
                    }
                }
            }

            List<String> roommates = new ArrayList<>();
            Map<String, Long> balances = new HashMap<>();
            for (int i = 0; i < roommateCount; i++) {
                String name = readLine(scanner, "Enter roommate " + (i + 1) + "'s name: ");
                if (name == null) {
                    return;
                }
                while (name.isEmpty() || findRoommate(roommates, name) != null) {
                    System.out.println(name.isEmpty()
                            ? "Name cannot be empty."
                            : "That roommate is already on the list.");
                    name = readLine(scanner, "Enter roommate " + (i + 1) + "'s name: ");
                    if (name == null) {
                        return;
                    }
                }
                roommates.add(name);
                balances.put(name, 0L);
            }

            List<Expense> expenses = new ArrayList<>();
            while (true) {
                System.out.println();
                System.out.println("Shared Expense Tracker");
                System.out.println("1. Add an expense");
                System.out.println("2. View expense log");
                System.out.println("3. Show who owes whom");
                System.out.println("0. Quit");

                String choice = readLine(scanner, "Choose an option: ");
                if (choice == null) {
                    return;
                }

                switch (choice) {
                    case "1":
                        if (!addExpense(scanner, roommates, expenses, balances)) {
                            return;
                        }
                        break;
                    case "2":
                        printExpenseLog(expenses);
                        break;
                    case "3":
                        printSettlement(roommates, balances);
                        break;
                    case "0":
                        System.out.println("Goodbye!");
                        return;
                    default:
                        System.out.println("Please choose a valid menu option.");
                }
            }
        }
    }

    private static boolean addExpense(
            Scanner scanner,
            List<String> roommates,
            List<Expense> expenses,
            Map<String, Long> balances) {
        String payerInput = readLine(scanner, "Who paid? ");
        if (payerInput == null) {
            return false;
        }

        String payer = findRoommate(roommates, payerInput);
        while (payer == null) {
            System.out.println("Enter a name from the roommate list.");
            payerInput = readLine(scanner, "Who paid? ");
            if (payerInput == null) {
                return false;
            }
            payer = findRoommate(roommates, payerInput);
        }

        Long amountCents = readAmount(scanner);
        if (amountCents == null) {
            return false;
        }

        String description = readLine(scanner, "What was it for? ");
        if (description == null) {
            return false;
        }
        while (description.isEmpty()) {
            System.out.println("Description cannot be empty.");
            description = readLine(scanner, "What was it for? ");
            if (description == null) {
                return false;
            }
        }

        long baseShare = amountCents / roommates.size();
        long remainder = amountCents % roommates.size();
        for (int i = 0; i < roommates.size(); i++) {
            String roommate = roommates.get(i);
            long share = baseShare + (i < remainder ? 1 : 0);
            balances.put(roommate, balances.get(roommate) - share);
        }
        balances.put(payer, balances.get(payer) + amountCents);
        expenses.add(new Expense(payer, amountCents, description));
        System.out.println("Expense added.");
        return true;
    }

    private static Long readAmount(Scanner scanner) {
        while (true) {
            String amountInput = readLine(scanner, "Amount paid: $");
            if (amountInput == null) {
                return null;
            }
            try {
                long amountCents = new BigDecimal(amountInput).movePointRight(2).longValueExact();
                if (amountCents > 0) {
                    return amountCents;
                }
                System.out.println("Enter an amount greater than zero.");
            } catch (NumberFormatException | ArithmeticException exception) {
                System.out.println("Enter a valid amount with no more than two decimal places.");
            }
        }
    }

    private static String findRoommate(List<String> roommates, String name) {
        for (String roommate : roommates) {
            if (roommate.equalsIgnoreCase(name)) {
                return roommate;
            }
        }
        return null;
    }

    private static String readLine(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.hasNextLine() ? scanner.nextLine().trim() : null;
    }

    private static void printExpenseLog(List<Expense> expenses) {
        System.out.println();
        System.out.println("Expense Log");
        if (expenses.isEmpty()) {
            System.out.println("No expenses have been recorded.");
            return;
        }
        for (int i = 0; i < expenses.size(); i++) {
            Expense expense = expenses.get(i);
            System.out.println((i + 1) + ". " + expense.description
                    + " - " + formatMoney(expense.amountCents)
                    + " paid by " + expense.payer);
        }
    }

    private static void printSettlement(List<String> roommates, Map<String, Long> balances) {
        List<Settlement> debtors = new ArrayList<>();
        List<Settlement> creditors = new ArrayList<>();
        for (String roommate : roommates) {
            long balance = balances.get(roommate);
            if (balance < 0) {
                debtors.add(new Settlement(roommate, -balance));
            } else if (balance > 0) {
                creditors.add(new Settlement(roommate, balance));
            }
        }

        System.out.println();
        System.out.println("Settlement Summary");
        if (debtors.isEmpty()) {
            System.out.println("Everyone is settled up.");
            return;
        }

        int debtorIndex = 0;
        int creditorIndex = 0;
        while (debtorIndex < debtors.size() && creditorIndex < creditors.size()) {
            Settlement debtor = debtors.get(debtorIndex);
            Settlement creditor = creditors.get(creditorIndex);
            long amount = Math.min(debtor.remainingCents, creditor.remainingCents);
            System.out.println(debtor.name + " owes " + creditor.name + " "
                    + formatMoney(amount));

            debtor.remainingCents -= amount;
            creditor.remainingCents -= amount;
            if (debtor.remainingCents == 0) {
                debtorIndex++;
            }
            if (creditor.remainingCents == 0) {
                creditorIndex++;
            }
        }
    }

    private static String formatMoney(long amountCents) {
        return String.format(Locale.ROOT, "$%d.%02d", amountCents / 100, amountCents % 100);
    }

    private static final class Expense {
        private final String payer;
        private final long amountCents;
        private final String description;

        private Expense(String payer, long amountCents, String description) {
            this.payer = payer;
            this.amountCents = amountCents;
            this.description = description;
        }
    }

    private static final class Settlement {
        private final String name;
        private long remainingCents;

        private Settlement(String name, long remainingCents) {
            this.name = name;
            this.remainingCents = remainingCents;
        }
    }
}
