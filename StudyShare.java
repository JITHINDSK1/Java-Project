import java.util.*;

// CO2: Design and implement Abstract Data Types (ADTs).
// This Note class acts as a custom ADT to encapsulate note properties and state.
class Note {
    String id;
    String title;
    String subject;
    String uploader;
    int downloads;
    
    public Note(String id, String title, String subject, String uploader) {
        this.id = id;
        this.title = title;
        this.subject = subject;
        this.uploader = uploader;
        this.downloads = 0;
    }
    
    @Override
    public String toString() {
        return "[" + id + "] " + title + " | Subject: " + subject + 
               " | By: " + uploader + " | Downloads: " + downloads;
    }
}

public class StudyShare {
    
    // CO4: Design and implement hash-based data structures and leverage Java Collections (Map).
    // Justification: HashMap provides O(1) average time complexity for fast lookup and updates by ID.
    private static HashMap<String, Note> notesMap = new HashMap<>();
    
    // CO2: Implement ADTs using arrays. CO4: Leverage Java Collections (List).
    // Justification: ArrayList is used here over linked lists to provide O(1) index-based access 
    // and maintain the chronological insertion order of all notes.
    private static ArrayList<Note> notesList = new ArrayList<>();
    
    // CO4: Hash-based data structures (hash tables with chaining-like behavior).
    // Maps a String (Subject) to a List of Notes, ensuring efficient, scalable categorization.
    private static HashMap<String, ArrayList<Note>> subjectMap = new HashMap<>();
    
    // CO3: Apply stacks to model real-world workflows.
    // Justification: A Stack (LIFO) perfectly models a "Search History" workflow, allowing 
    // users to see or backtrack their most recently searched terms first.
    private static Stack<String> searchHistory = new Stack<>();
    
    // CO3: Apply queues to model real-world workflows.
    // Justification: A Queue (FIFO) is selected based on performance considerations for a 
    // download manager, ensuring notes are processed in the exact order they were requested.
    private static Queue<String> downloadQueue = new LinkedList<>();
    
    // CO3: Implement heaps and priority queues for scenarios requiring prioritized processing.
    // CO1: Algorithmic efficiency. A Max-Heap ensures that extracting the most downloaded note 
    // is efficient: O(log n) for updates/removals and O(1) for peeking the max element.
    private static PriorityQueue<Note> trendingNotes = 
        new PriorityQueue<>((a, b) -> Integer.compare(b.downloads, a.downloads));
    
    private static int noteCounter = 1;
    private static String currentUser = "";
    
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        
        initializeSubjects();
        
        System.out.println("========== WELCOME TO STUDYSHARE ==========\n");
        System.out.print("Enter your name: ");
        currentUser = sc.nextLine();
        
        mainMenu(sc);
    }
    
    // CO4: Initialization of Hash-based data structure mapping.
    private static void initializeSubjects() {
        subjectMap.put("DSA", new ArrayList<>());
        subjectMap.put("WebDev", new ArrayList<>());
        subjectMap.put("DBMS", new ArrayList<>());
        subjectMap.put("OS", new ArrayList<>());
        subjectMap.put("CompilerDesign", new ArrayList<>());
    }
    
    private static void mainMenu(Scanner sc) {
        while (true) {
            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("Logged in as: " + currentUser + "\n");
            System.out.println("1. Upload Notes");
            System.out.println("2. Browse All Notes");
            System.out.println("3. Search Notes");
            System.out.println("4. Filter by Subject");
            System.out.println("5. View Trending Notes");
            System.out.println("6. Download Queue");
            System.out.println("7. My Uploaded Notes");
            System.out.println("8. Search History");
            System.out.println("9. Exit");
            System.out.print("\nChoose option (1-9): ");
            
            int choice = sc.nextInt();
            sc.nextLine();
            
            switch (choice) {
                case 1: uploadNotes(sc); break;
                case 2: browseNotes(); break;
                case 3: searchNotes(sc); break;
                case 4: filterBySubject(sc); break;
                case 5: viewTrendingNotes(); break;
                case 6: downloadNotes(sc); break;
                case 7: myUploadedNotes(); break;
                case 8: viewSearchHistory(); break;
                case 9: 
                    System.out.println("\nThank you for using StudyShare!");
                    return;
                default:
                    System.out.println("Invalid choice! Try again.");
            }
        }
    }
    
    // ===== UPLOAD NOTES =====
    private static void uploadNotes(Scanner sc) {
        System.out.println("\n--- UPLOAD NOTES ---");
        
        System.out.print("Enter note title: ");
        String title = sc.nextLine();
        
        System.out.println("\nChoose subject:");
        System.out.println("1. DSA");
        System.out.println("2. WebDev");
        System.out.println("3. DBMS");
        System.out.println("4. OS");
        System.out.println("5. CompilerDesign");
        System.out.print("Choose (1-5): ");
        
        int subjectChoice = sc.nextInt();
        sc.nextLine();
        
        String[] subjects = {"DSA", "WebDev", "DBMS", "OS", "CompilerDesign"};
        String subject = subjects[subjectChoice - 1];
        
        String noteId = "NOTE-" + noteCounter++;
        Note note = new Note(noteId, title, subject, currentUser);
        
        // CO4: O(1) average time complexity update to HashMap
        notesMap.put(noteId, note);
        
        // CO2: O(1) amortized time complexity insertion at the end of the ArrayList
        notesList.add(note);
        
        // CO4: O(1) lookup followed by O(1) insertion to achieve chaining-like bucketing
        subjectMap.get(subject).add(note);
        
        System.out.println("\n✓ Note uploaded successfully!");
        System.out.println("Note ID: " + noteId);
        System.out.println(note);
    }
    
    // ===== BROWSE ALL NOTES =====
    // CO2: Traverse operations on Array-based ADT.
    // CO1: Time complexity is Θ(n) where n is the number of total notes. Space is O(1) auxiliary.
    private static void browseNotes() {
        System.out.println("\n--- ALL NOTES ---");
        System.out.println("Total notes: " + notesList.size() + "\n");
        
        if (notesList.isEmpty()) {
            System.out.println("No notes yet. Be the first to upload!");
            return;
        }
        
        for (int i = 0; i < notesList.size(); i++) {
            System.out.println((i + 1) + ". " + notesList.get(i));
        }
    }
    
    // ===== SEARCH NOTES =====
    // CO1: Implement and analyze classical searching algorithms.
    // Justification: Linear Search is implemented here. Time Complexity is O(n).
    // Binary search (O(log n)) cannot be used here because the data is not sorted by title, 
    // and dynamic inserts make maintaining a fully sorted array purely for string searching inefficient.
    private static void searchNotes(Scanner sc) {
        System.out.println("\n--- SEARCH NOTES ---");
        System.out.print("Enter search keyword: ");
        String keyword = sc.nextLine().toLowerCase();
        
        // CO3: Push operation on Stack. Time Complexity: O(1)
        searchHistory.push(keyword);
        
        ArrayList<Note> results = new ArrayList<>();
        
        // CO1: Linear search traversal comparing strings.
        for (Note note : notesList) {
            if (note.title.toLowerCase().contains(keyword) ||
                note.subject.toLowerCase().contains(keyword)) {
                results.add(note);
            }
        }
        
        System.out.println("\n--- SEARCH RESULTS ---");
        System.out.println("Found " + results.size() + " note(s)\n");
        
        if (results.isEmpty()) {
            System.out.println("No notes found matching '" + keyword + "'");
            return;
        }
        
        for (int i = 0; i < results.size(); i++) {
            System.out.println((i + 1) + ". " + results.get(i));
        }
    }
    
    // ===== FILTER BY SUBJECT =====
    // CO4: Leverage Map for fast lookup. 
    // CO1: Time complexity to retrieve the list is O(1) instead of an O(n) filter iteration.
    private static void filterBySubject(Scanner sc) {
        System.out.println("\n--- FILTER BY SUBJECT ---");
        System.out.println("1. DSA");
        System.out.println("2. WebDev");
        System.out.println("3. DBMS");
        System.out.println("4. OS");
        System.out.println("5. CompilerDesign");
        System.out.print("Choose subject (1-5): ");
        
        int choice = sc.nextInt();
        sc.nextLine();
        
        String[] subjects = {"DSA", "WebDev", "DBMS", "OS", "CompilerDesign"};
        String selectedSubject = subjects[choice - 1];
        
        // O(1) lookup using hash-based data structure
        ArrayList<Note> subjectNotes = subjectMap.get(selectedSubject);
        
        System.out.println("\n--- " + selectedSubject + " NOTES ---");
        System.out.println("Total notes: " + subjectNotes.size() + "\n");
        
        if (subjectNotes.isEmpty()) {
            System.out.println("No notes in this subject yet.");
            return;
        }
        
        for (int i = 0; i < subjectNotes.size(); i++) {
            System.out.println((i + 1) + ". " + subjectNotes.get(i));
        }
    }
    
    // ===== TRENDING NOTES =====
    // CO3: Implement heaps and priority queues for prioritized processing.
    // CO1: Analyze algorithmic efficiency. Inserting 'n' elements into a priority queue 
    // acts as a Heap Sort mechanism. Building the heap takes O(n log n) or O(n) based on internal implementation, 
    // and extracting the top 5 elements takes O(k log n) where k=5. Space complexity is O(n).
    private static void viewTrendingNotes() {
        System.out.println("\n--- TRENDING NOTES (Most Downloaded) ---");
        
        if (notesList.isEmpty()) {
            System.out.println("No notes yet.");
            return;
        }
        
        // Max Heap prioritization workflow based on 'downloads' count
        PriorityQueue<Note> trending = 
            new PriorityQueue<>((a, b) -> Integer.compare(b.downloads, a.downloads));
        trending.addAll(notesList);
        
        System.out.println("Top notes by downloads:\n");
        
        int count = 0;
        // Extracting top priority items
        while (!trending.isEmpty() && count < 5) {
            Note note = trending.poll();
            System.out.println((count + 1) + ". " + note);
            count++;
        }
    }
    
    // ===== DOWNLOAD QUEUE =====
    // CO3: Apply queues to model real-world workflows.
    // Enqueue operation (offer) is O(1). Ensures fair, ordered processing (FIFO) of download requests.
    private static void downloadNotes(Scanner sc) {
        System.out.println("\n--- DOWNLOAD NOTES ---");
        
        System.out.print("Enter note ID to download (or 'view' to see queue): ");
        String input = sc.nextLine();
        
        if (input.equalsIgnoreCase("view")) {
            System.out.println("\n--- Download Queue ---");
            System.out.println("Queue size: " + downloadQueue.size());
            
            // CO3: Non-destructive traversal of Queue ADT
            Queue<String> tempQueue = new LinkedList<>(downloadQueue);
            int count = 1;
            while (!tempQueue.isEmpty()) {
                String noteId = tempQueue.poll();
                System.out.println(count + ". " + noteId);
                count++;
            }
            return;
        }
        
        // CO4: Fast O(1) lookup using Hash Map to verify existence before queueing
        Note note = notesMap.get(input);
        
        if (note == null) {
            System.out.println("Note not found!");
            return;
        }
        
        // Add to rear of the queue
        downloadQueue.offer(input);
        System.out.println("✓ Note added to download queue!");
        System.out.println("Queue position: " + downloadQueue.size());
        
        System.out.print("\nProcess downloads? (yes/no): ");
        String process = sc.nextLine();
        
        if (process.equalsIgnoreCase("yes")) {
            processDownloads();
        }
    }
    
    // CO3: Dequeue operation to model queue processing.
    // Time Complexity: O(k) where k is the number of items in the queue.
    private static void processDownloads() {
        System.out.println("\n--- PROCESSING DOWNLOADS ---");
        
        while (!downloadQueue.isEmpty()) {
            String noteId = downloadQueue.poll(); // Removes from front of queue
            Note note = notesMap.get(noteId);     // CO4: Hash Map fast lookup O(1)
            
            if (note != null) {
                note.downloads++; // Modifying state influences the Priority Queue (Heaps) later
                System.out.println("✓ Downloaded: " + note.title);
            }
        }
        
        System.out.println("\nAll downloads completed!");
    }
    
    // ===== MY UPLOADED NOTES =====
    // CO1: Time complexity is O(n) with linear search filtering based on the uploader string.
    private static void myUploadedNotes() {
        System.out.println("\n--- MY UPLOADED NOTES ---");
        
        ArrayList<Note> myNotes = new ArrayList<>();
        
        // Linear traversal
        for (Note note : notesList) {
            if (note.uploader.equals(currentUser)) {
                myNotes.add(note);
            }
        }
        
        System.out.println("Total uploaded: " + myNotes.size() + "\n");
        
        if (myNotes.isEmpty()) {
            System.out.println("You haven't uploaded any notes yet.");
            return;
        }
        
        for (int i = 0; i < myNotes.size(); i++) {
            System.out.println((i + 1) + ". " + myNotes.get(i));
        }
    }
    
    // ===== SEARCH HISTORY =====
    // CO3: Apply Stacks (LIFO behavior) to model real-world undo/history tracking workflows.
    // Pop operations are O(1). Space complexity is O(m) where m is the number of searches.
    private static void viewSearchHistory() {
        System.out.println("\n--- SEARCH HISTORY ---");
        
        if (searchHistory.isEmpty()) {
            System.out.println("No search history.");
            return;
        }
        
        // Create temporary stack to non-destructively display history in LIFO order
        Stack<String> tempStack = new Stack<>();
        tempStack.addAll(searchHistory);
        
        System.out.println("Recent searches (newest first):\n");
        
        int count = 1;
        while (!tempStack.isEmpty()) {
            System.out.println(count + ". " + tempStack.pop());
            count++;
        }
    }
}