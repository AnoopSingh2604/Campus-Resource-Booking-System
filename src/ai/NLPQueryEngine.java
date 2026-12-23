package ai;

import service.DBConnection;
import java.sql.*;
import java.util.*;

/**
 * NLPQueryEngine:
 * Vector Space Natural Language Model using TF-IDF (Term Frequency - Inverse Document Frequency)
 * and Cosine Similarity to semantically match unstructured user booking requests to facilities.
 */
public class NLPQueryEngine {

    public static class MatchResult {
        public int resourceId;
        public String name;
        public String type;
        public int capacity;
        public double cosineSimilarity; // 0.0 to 1.0

        public MatchResult(int resourceId, String name, String type, int capacity, double cosineSimilarity) {
            this.resourceId = resourceId;
            this.name = name;
            this.type = type;
            this.capacity = capacity;
            this.cosineSimilarity = Math.round(cosineSimilarity * 1000.0) / 10.0; // e.g. 84.5%
        }
    }

    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
        "a", "about", "an", "and", "are", "as", "at", "be", "by", "for", "from",
        "has", "he", "in", "is", "it", "its", "of", "on", "that", "the", "to",
        "was", "were", "will", "with", "i", "need", "want", "book", "find", "looking", "please"
    ));

    private Map<Integer, List<String>> corpusTokens = new HashMap<>();
    private Map<Integer, ResourceMeta> resourceMetas = new HashMap<>();
    private Map<String, Double> idfMap = new HashMap<>();

    private static class ResourceMeta {
        int id;
        String name;
        String type;
        int capacity;
        ResourceMeta(int id, String name, String type, int capacity) {
            this.id = id; this.name = name; this.type = type; this.capacity = capacity;
        }
    }

    public NLPQueryEngine() {
        trainCorpus();
    }

    public void trainCorpus() {
        corpusTokens.clear();
        resourceMetas.clear();
        idfMap.clear();

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT resource_id, resource_name, resource_type, capacity FROM resources WHERE status = 'AVAILABLE'")) {

            while (rs.next()) {
                int id = rs.getInt("resource_id");
                String name = rs.getString("resource_name");
                String type = rs.getString("resource_type");
                int cap = rs.getInt("capacity");

                resourceMetas.put(id, new ResourceMeta(id, name, type, cap));

                // Synthesize rich semantic document representation
                StringBuilder doc = new StringBuilder();
                doc.append(name.toLowerCase()).append(" ");
                doc.append(type.toLowerCase()).append(" ");
                if (type.equalsIgnoreCase("Lab")) {
                    doc.append("programming coding software workstations computers terminals linux servers electronics hardware experiment ");
                } else if (type.equalsIgnoreCase("Seminar Hall")) {
                    doc.append("presentation conference auditorium stage microphones speakers audience symposium keynote delegates ceremony ");
                } else if (type.equalsIgnoreCase("Conference Room")) {
                    doc.append("meeting discussion board executive syndicate interview committee round table scholars ");
                } else {
                    doc.append("lecture classroom teaching whiteboard smartboard blackboard students tutorial theory lesson exam ");
                }

                corpusTokens.put(id, tokenize(doc.toString()));
            }

            // Compute Inverse Document Frequency (IDF)
            int totalDocs = corpusTokens.size();
            Map<String, Integer> docFreq = new HashMap<>();
            for (List<String> tokens : corpusTokens.values()) {
                Set<String> uniqueInDoc = new HashSet<>(tokens);
                for (String t : uniqueInDoc) {
                    docFreq.put(t, docFreq.getOrDefault(t, 0) + 1);
                }
            }

            for (Map.Entry<String, Integer> e : docFreq.entrySet()) {
                double idf = Math.log((double) (totalDocs + 1) / (e.getValue() + 1)) + 1.0;
                idfMap.put(e.getKey(), idf);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<MatchResult> searchByQuery(String naturalLanguageQuery, int topK) {
        List<String> queryTokens = tokenize(naturalLanguageQuery);
        if (queryTokens.isEmpty() || corpusTokens.isEmpty()) return new ArrayList<>();

        // Compute Query TF-IDF Vector
        Map<String, Double> queryVector = computeTfIdfVector(queryTokens);
        double queryMagnitude = computeMagnitude(queryVector);
        if (queryMagnitude == 0) return new ArrayList<>();

        List<MatchResult> matches = new ArrayList<>();

        for (Map.Entry<Integer, List<String>> entry : corpusTokens.entrySet()) {
            int resId = entry.getKey();
            Map<String, Double> docVector = computeTfIdfVector(entry.getValue());
            double docMagnitude = computeMagnitude(docVector);

            if (docMagnitude > 0) {
                // Compute Cosine Similarity = dot(A, B) / (|A| * |B|)
                double dotProduct = 0.0;
                for (String term : queryVector.keySet()) {
                    if (docVector.containsKey(term)) {
                        dotProduct += queryVector.get(term) * docVector.get(term);
                    }
                }
                double similarity = dotProduct / (queryMagnitude * docMagnitude);
                if (similarity > 0.05) {
                    ResourceMeta m = resourceMetas.get(resId);
                    matches.add(new MatchResult(m.id, m.name, m.type, m.capacity, similarity));
                }
            }
        }

        // Sort descending by cosine similarity score
        matches.sort((a, b) -> Double.compare(b.cosineSimilarity, a.cosineSimilarity));
        return matches.subList(0, Math.min(topK, matches.size()));
    }

    private List<String> tokenize(String text) {
        List<String> tokens = new ArrayList<>();
        if (text == null) return tokens;

        String cleaned = text.toLowerCase().replaceAll("[^a-z0-9\\s]", " ");
        String[] words = cleaned.split("\\s+");
        for (String w : words) {
            if (w.length() >= 2 && !STOP_WORDS.contains(w)) {
                tokens.add(w);
            }
        }
        return tokens;
    }

    private Map<String, Double> computeTfIdfVector(List<String> tokens) {
        Map<String, Double> vector = new HashMap<>();
        if (tokens.isEmpty()) return vector;

        // Term Frequency (TF)
        Map<String, Integer> counts = new HashMap<>();
        for (String t : tokens) {
            counts.put(t, counts.getOrDefault(t, 0) + 1);
        }

        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            double tf = (double) e.getValue() / tokens.size();
            double idf = idfMap.getOrDefault(e.getKey(), 1.0);
            vector.put(e.getKey(), tf * idf);
        }
        return vector;
    }

    private double computeMagnitude(Map<String, Double> vector) {
        double sum = 0.0;
        for (double val : vector.values()) {
            sum += val * val;
        }
        return Math.sqrt(sum);
    }
}
