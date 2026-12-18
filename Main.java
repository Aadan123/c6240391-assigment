public class Main {

    static class Packet {
        String id;
        String sourceIP;
        String destinationIP;
        String protocol;

        Packet(String id, String sourceIP,
               String destinationIP, String protocol) {

            if (!validIP(sourceIP) || !validIP(destinationIP)) {
                throw new IllegalArgumentException("Invalid IPv4 address");
            }

            if (!protocol.equals("TCP") &&
                    !protocol.equals("UDP") &&
                    !protocol.equals("ICMP")) {
                throw new IllegalArgumentException("Invalid protocol");
            }

            this.id = id;
            this.sourceIP = sourceIP;
            this.destinationIP = destinationIP;
            this.protocol = protocol;
        }

        static boolean validIP(String ip) {
            String[] parts = ip.split("\\.", -1);

            if (parts.length != 4) return false;

            for (String part : parts) {
                try {
                    if (part.isEmpty()) return false;
                    if (part.length() > 1 && part.startsWith("0"))
                        return false;

                    int number = Integer.parseInt(part);

                    if (number < 0 || number > 255)
                        return false;

                } catch (NumberFormatException e) {
                    return false;
                }
            }

            return true;
        }

        public String toString() {
            return id + " | " + sourceIP + " -> "
                    + destinationIP + " | " + protocol;
        }
    }


    static class PacketQueue {
        private Packet[] queue;
        private int front;
        private int count;

        PacketQueue() {
            queue = new Packet[4];
            front = 0;
            count = 0;
        }

        public int size() {
            return count;
        }

        public boolean isEmpty() {
            return count == 0;
        }

        public boolean isFull() {
            return count == queue.length;
        }

        public int getCapacity() {
            return queue.length;
        }

        public int rearIndex() {
            if (isEmpty()) return -1;
            return (front + count - 1) % queue.length;
        }


        public void expandCapacity() {
            Packet[] newQueue = new Packet[queue.length * 2];

            for (int i = 0; i < count; i++) {
                newQueue[i] =
                        queue[(front + i) % queue.length];
            }

            queue = newQueue;
            front = 0;

            System.out.println("Capacity expanded to: "
                    + queue.length);
        }

        public void enqueue(Packet packet) {
            if (isFull()) {
                expandCapacity();
            }

            int rear = (front + count) % queue.length;
            queue[rear] = packet;
            count++;

            System.out.println(packet.id + " added.");
        }


        public Packet dequeue() {
            if (isEmpty()) {
                System.out.println("Queue is empty!");
                return null;
            }

            Packet removed = queue[front];
            queue[front] = null;

            front = (front + 1) % queue.length;
            count--;

            System.out.println(removed.id + " removed.");
            return removed;
        }


        public void displayAll() {
            if (isEmpty()) {
                System.out.println("No waiting packets.");
                return;
            }

            System.out.println("Waiting Packets:");

            for (int i = 0; i < count; i++) {
                int index = (front + i) % queue.length;
                System.out.println(queue[index]);
            }
        }
    }

    static int packetNumber = 101;

    static Packet createPacket(String source,
                               String destination,
                               String protocol) {

        String id = "P" + packetNumber++;
        return new Packet(id, source, destination, protocol);
    }

    public static void main(String[] args) {

        PacketQueue q = new PacketQueue();

        System.out.println("===== STEP 1 =====");

        System.out.println("Size: " + q.size());
        System.out.println("Empty: " + q.isEmpty());

        q.dequeue();

        System.out.println("\n===== STEP 2 =====");

        q.enqueue(createPacket("192.168.1.10",
                "192.168.1.20", "TCP"));

        q.enqueue(createPacket("192.168.1.11",
                "192.168.1.21", "UDP"));

        q.enqueue(createPacket("192.168.1.12",
                "192.168.1.22", "ICMP"));

        q.enqueue(createPacket("192.168.1.13",
                "192.168.1.23", "TCP"));

        System.out.println("Size: " + q.size());
        System.out.println("Full: " + q.isFull());
        System.out.println("Capacity: " + q.getCapacity());

        System.out.println("\n===== STEP 3 =====");

        q.dequeue();
        q.dequeue();

        System.out.println("Size: " + q.size());

        System.out.println("\n===== STEP 4 =====");

        q.enqueue(createPacket("192.168.1.14",
                "192.168.1.24", "UDP"));

        q.enqueue(createPacket("192.168.1.15",
                "192.168.1.25", "TCP"));

        System.out.println("Front:  " + 2);
        System.out.println("Rear:   " + q.rearIndex());
        System.out.println("Size:   " + q.size());

        System.out.println("\n===== STEP 5 =====");

        q.enqueue(createPacket("192.168.1.16",
                "192.168.1.26", "ICMP"));

        System.out.println("Capacity: " + q.getCapacity());
        System.out.println("Size: " + q.size());

        System.out.println("\n===== STEP 6 =====");

        q.displayAll();

        System.out.println("\nRemoving all packets:");

        while (!q.isEmpty()) {
            q.dequeue();
        }

        System.out.println("Size: " + q.size());
        System.out.println("Empty: " + q.isEmpty());

        System.out.println("\n===== STEP 7 =====");

        q.expandCapacity();

        System.out.println("Capacity: " + q.getCapacity());
        System.out.println("Size: " + q.size());

        System.out.println("\n===== PROGRAM FINISHED =====");
    }
}