public class Transaction {

    private String transactionId;
    private String branchId;
    private String accountNumber;
    private double amount;
    private String transactionType;

    public Transaction(
            String transactionId,
            String branchId,
            String accountNumber,
            double amount,
            String transactionType) {

        this.transactionId = transactionId;
        this.branchId = branchId;
        this.accountNumber = accountNumber;
        this.amount = amount;
        this.transactionType = transactionType;
    }

    @Override
    public String toString() {
        return transactionId + "|" +
               branchId + "|" +
               accountNumber + "|" +
               amount + "|" +
               transactionType;
    }
}
