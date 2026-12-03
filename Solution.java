
class Solution {
    public int[] sortItems(int n, int m, int[] group,
                           List<List<Integer>> beforeItems) {

        // Assign a unique group to every ungrouped item
        for (int i = 0; i < n; i++) {
            if (group[i] == -1) {
                group[i] = m++;
            }
        }

        // Graphs for items and groups
        List<Integer>[] itemGraph = new ArrayList[n];
        List<Integer>[] groupGraph = new ArrayList[m];

        for (int i = 0; i < n; i++) {
            itemGraph[i] = new ArrayList<>();
        }

        for (int i = 0; i < m; i++) {
            groupGraph[i] = new ArrayList<>();
        }

        int[] itemIndegree = new int[n];
        int[] groupIndegree = new int[m];

        // Build dependency graphs
        for (int i = 0; i < n; i++) {
            for (int prev : beforeItems.get(i)) {

                if (group[prev] == group[i]) {
                    itemGraph[prev].add(i);
                    itemIndegree[i]++;
                } else {
                    groupGraph[group[prev]].add(group[i]);
                    groupIndegree[group[i]]++;
                }
            }
        }

        // Topologically sort items
        List<Integer> sortedItems =
            topologicalSort(itemGraph, itemIndegree, n);

        // Topologically sort groups
        List<Integer> sortedGroups =
            topologicalSort(groupGraph, groupIndegree, m);

        if (sortedItems.size() != n ||
            sortedGroups.size() != m) {
            return new int[0];
        }

        // Store sorted items by group
        List<Integer>[] groupedItems = new ArrayList[m];

        for (int i = 0; i < m; i++) {
            groupedItems[i] = new ArrayList<>();
        }

        for (int item : sortedItems) {
            groupedItems[group[item]].add(item);
        }

        // Construct final answer using group order
        int[] answer = new int[n];
        int index = 0;

        for (int g : sortedGroups) {
            for (int item : groupedItems[g]) {
                answer[index++] = item;
            }
        }

        return answer;
    }

    private List<Integer> topologicalSort(
            List<Integer>[] graph,
            int[] indegree,
            int size) {

        Queue<Integer> queue = new LinkedList<>();
        List<Integer> result = new ArrayList<>();

        for (int i = 0; i < size; i++) {
            if (indegree[i] == 0) {
                queue.offer(i);
            }
        }

        while (!queue.isEmpty()) {
            int node = queue.poll();
            result.add(node);

            for (int next : graph[node]) {
                indegree[next]--;

                if (indegree[next] == 0) {
                    queue.offer(next);
                }
            }
        }

        return result;
    }
}
