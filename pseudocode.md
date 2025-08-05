# Music Recommendation System Pseudocode

## System Initialization

```
start
    initialize graph as empty graph structure
    initialize scanner for user input
    load graph data from file using GraphDataManager
    if loading fails then
        display error message
        exit system
    end if
    display welcome message
    set running ← true
end
```

## Main Application Loop

```
while running = true do
    display main menu options
    get user choice from input
    
    if choice = "1" then
        call handleRecommendationsAndVisualization()
    else if choice = "2" then
        call handleNodeManagement()
    else if choice = "3" then
        call handleEdgeManagement()
    else if choice = "4" then
        call showUserHistory()
    else if choice = "5" then
        call backupData()
    else if choice = "6" then
        call runDemo()
    else if choice = "7" then
        call exitApplication()
        set running ← false
    else
        display "Invalid choice"
    end if
end while
```

## BFS Recommendation Engine Core Algorithm

```
function generateRecommendations(targetUserId, maxDepth, graph, userHistory)
start
    initialize recommendations as empty list
    initialize queue for BFS traversal
    
    // Initialize BFS with starting user
    create initialState with nodeId ← targetUserId, depth ← 0, 
                           path ← [targetUserId], score ← 1.0
    add initialState to queue
    
    // BFS traversal with depth limitation
    while queue is not empty do
        currentState ← remove first element from queue
        currentNode ← currentState.nodeId
        currentDepth ← currentState.depth
        currentPath ← currentState.path
        currentScore ← currentState.score
        
        // Check depth limit
        if currentDepth >= maxDepth then
            continue to next iteration
        end if
        
        // Explore all neighbors
        neighbors ← get neighbors of currentNode from graph
        for each neighbor in neighbors do
            neighborId ← neighbor.nodeId
            edgeWeight ← neighbor.weight
            
            // Calculate new path and score
            newPath ← copy of currentPath
            add neighborId to newPath
            newScore ← currentScore * (edgeWeight / 10.0)
            newDepth ← currentDepth + 1
            
            // Check if neighbor is a song not in user history
            neighborNode ← get node neighborId from graph
            if neighborNode.nodeType = "SONG" and 
               neighborId not in userHistory then
                create recommendation with songId ← neighborId,
                                          score ← newScore,
                                          path ← newPath,
                                          pathLength ← newDepth
                add recommendation to recommendations
            end if
            
            // Continue traversal if within limits
            if newDepth < maxDepth and neighborId not in currentPath then
                create newState with nodeId ← neighborId,
                                   depth ← newDepth,
                                   path ← newPath,
                                   score ← newScore
                add newState to queue
            end if
        end for
    end while
    
    // Rank and filter recommendations
    rankedRecommendations ← call rankRecommendations(recommendations)
    return rankedRecommendations
end
```

## Recommendation Ranking Algorithm

```
function rankRecommendations(recommendations)
start
    initialize uniqueRecommendations as empty map
    
    // Remove duplicates, keeping best score/shortest path
    for each recommendation in recommendations do
        songId ← recommendation.songId
        if songId not in uniqueRecommendations then
            add recommendation to uniqueRecommendations with key songId
        else
            existingRec ← uniqueRecommendations[songId]
            if recommendation.score > existingRec.score or
               (recommendation.score = existingRec.score and 
                recommendation.pathLength < existingRec.pathLength) then
                replace uniqueRecommendations[songId] with recommendation
            end if
        end if
    end for
    
    // Convert to list and sort
    finalRecommendations ← convert uniqueRecommendations values to list
    sort finalRecommendations by score descending, then by pathLength ascending
    
    // Limit to top 10 recommendations
    if size of finalRecommendations > 10 then
        truncate finalRecommendations to first 10 elements
    end if
    
    return finalRecommendations
end
```

## Graph Data Structure Operations

```
function addNode(nodeId, nodeType, metadata)
start
    if nodeId already exists in graph then
        display error "Node already exists"
        return false
    end if
    
    create newNode with id ← nodeId, type ← nodeType, metadata ← metadata
    add newNode to graph.nodes with key nodeId
    initialize empty neighbor list for nodeId in adjacencyList
    save graph to file
    return true
end

function addEdge(fromId, toId, weight, edgeType)
start
    if fromId not in graph.nodes or toId not in graph.nodes then
        display error "One or both nodes not found"
        return false
    end if
    
    // Add bidirectional edge
    create neighbor1 with nodeId ← toId, weight ← weight, edgeType ← edgeType
    add neighbor1 to adjacencyList[fromId]
    
    create neighbor2 with nodeId ← fromId, weight ← weight, edgeType ← edgeType
    add neighbor2 to adjacencyList[toId]
    
    save graph to file
    return true
end

function removeNode(nodeId)
start
    if nodeId not in graph.nodes then
        display error "Node not found"
        return false
    end if
    
    // Remove all edges connected to this node
    for each otherNodeId in adjacencyList.keys do
        remove all neighbors with nodeId = nodeId from adjacencyList[otherNodeId]
    end for
    
    // Remove node itself
    remove nodeId from graph.nodes
    remove nodeId from adjacencyList
    save graph to file
    return true
end
```

## User History Filtering

```
function filterUserHistory(userId, graph)
start
    initialize listenedSongs as empty set
    
    neighbors ← get neighbors of userId from graph
    for each neighbor in neighbors do
        neighborId ← neighbor.nodeId
        edgeType ← neighbor.edgeType
        
        if edgeType = "LISTENS_TO" then
            neighborNode ← get node neighborId from graph
            if neighborNode.nodeType = "SONG" then
                add neighborId to listenedSongs
            end if
        end if
    end for
    
    return listenedSongs
end
```

## GUI Visualization System

```
function showGraphGUI(graph, recommendations, targetUser)
start
    // Initialize window and components
    create main window with title "Interactive Music Recommendation Graph"
    set window size to 1400x900
    set background color to dark theme
    
    // Create split pane layout
    create graphPanel for graph visualization
    create summaryPanel for recommendation summary
    create splitPane with graphPanel and summaryPanel
    
    // Initialize node positions using force-directed layout
    nodePositions ← calculate initial positions for all nodes
    
    // Set up mouse event handlers
    add mousePressed handler:
        if click is on node then
            set selectedNode ← clicked node
            set dragging ← true
        else
            set panning ← true
            set panStart ← click position
        end if
    
    add mouseDragged handler:
        if dragging = true then
            update selectedNode position to mouse position
        else if panning = true then
            calculate pan offset from mouse movement
            update all node positions by pan offset
        end if
        repaint graph
    
    add mouseReleased handler:
        set dragging ← false
        set panning ← false
        set selectedNode ← null
    
    // Render graph with highlighting
    add paintComponent handler:
        clear background with dark color
        
        // Draw edges with different colors for recommendations
        for each edge in graph do
            if edge is part of recommendation path then
                set edge color to highlight color
                set edge thickness to bold
            else
                set edge color to default
                set edge thickness to normal
            end if
            draw line between connected nodes
        end for
        
        // Draw nodes with type-specific colors
        for each node in graph do
            position ← nodePositions[node.id]
            if node.type = "USER" then
                set color to green
            else if node.type = "SONG" then
                set color to blue
            else if node.type = "ARTIST" then
                set color to yellow
            else if node.type = "GENRE" then
                set color to cyan
            end if
            
            if node.id = targetUser then
                set border to thick red border
            end if
            
            draw filled circle at position with color
            draw node label
        end for
    
    display window
end
```

## Output Formatting and Summary Generation

```
function generateRecommendationSummary(userId, recommendations, graph)
start
    initialize summary as formatted string builder
    
    // Header section
    add "RECOMMENDATION SUMMARY FOR USER: " + userId to summary
    add separator line to summary
    
    if recommendations is empty then
        add "No recommendations found" to summary
        return beautify summary with blue border
    end if
    
    // Categorize recommendations
    initialize songCount ← 0
    initialize artistSet as empty set
    initialize recommendedFriends as empty set
    
    for each recommendation in recommendations do
        songCount ← songCount + 1
        songNode ← get node recommendation.songId from graph
        
        // Find connected artists
        neighbors ← get neighbors of recommendation.songId from graph
        for each neighbor in neighbors do
            neighborNode ← get node neighbor.nodeId from graph
            if neighborNode.type = "ARTIST" then
                add neighborNode.name to artistSet
            end if
        end for
        
        // Find recommended friends through path analysis
        path ← recommendation.path
        for each nodeId in path do
            node ← get node nodeId from graph
            if node.type = "USER" and nodeId ≠ userId then
                add node.name to recommendedFriends
            end if
        end for
    end for
    
    // Generate summary statistics
    add "Songs Recommended: " + songCount to summary
    add "Artists Featured: " + size of artistSet to summary
    add "Potential Music Friends: " + size of recommendedFriends to summary
    
    // Add detailed lists
    if artistSet is not empty then
        add "Featured Artists:" to summary
        for each artist in artistSet do
            add "- " + artist to summary
        end for
    end if
    
    if recommendedFriends is not empty then
        add "Recommended Friends:" to summary
        for each friend in recommendedFriends do
            add "- " + friend to summary
        end for
    end if
    
    return beautify summary with blue border
end
```

## Data Persistence Operations

```
function saveGraphData(graph)
start
    // Convert graph to serializable format
    nodeData ← convert all nodes to string format
    edgeData ← convert all edges to string format
    
    // Write to file
    open output file "graph_data.txt"
    write "[NODES]" header
    for each node in nodeData do
        write node in format "ID|TYPE|NAME|TITLE"
    end for
    
    write "[EDGES]" header
    for each edge in edgeData do
        write edge in format "FROM|TO|WEIGHT|TYPE"
    end for
    
    close file
    display "Graph saved successfully"
end

function loadGraphData()
start
    initialize nodes as empty list
    initialize edges as empty list
    
    open input file "graph_data.txt"
    currentSection ← ""
    
    while not end of file do
        line ← read next line
        if line starts with "[NODES]" then
            currentSection ← "NODES"
        else if line starts with "[EDGES]" then
            currentSection ← "EDGES"
        else if line is not comment and not empty then
            if currentSection = "NODES" then
                parse line into node components
                create node object
                add node to nodes list
            else if currentSection = "EDGES" then
                parse line into edge components
                create edge object
                add edge to edges list
            end if
        end if
    end while
    
    close file
    return graph data structure with nodes and edges
end
```

## System Demonstration Flow

```
function runDemo()
start
    display "DEMO MODE" header
    
    // Display current graph structure
    call renderGraph(graph)
    
    // Find available user for demonstration
    targetUser ← "U1"
    if targetUser not in graph.nodes then
        for each node in graph.nodes do
            if node.type = "USER" then
                targetUser ← node.id
                break
            end if
        end for
    end if
    
    if targetUser not found then
        display "No users available for demo"
        return
    end if
    
    // Generate and display recommendations
    userHistory ← call filterUserHistory(targetUser, graph)
    recommendations ← call generateRecommendations(targetUser, 3, graph, userHistory)
    
    display "User History for " + targetUser + ": " + userHistory
    display formatted recommendations output
    
    // Show recommendation paths if available
    if recommendations is not empty then
        call renderRecommendationPaths(recommendations, graph)
    end if
    
    // Display graph statistics
    call renderGraphStats(graph)
    
    display "Demo completed" message
end
```

## Application Lifecycle Management

```
function exitApplication()
start
    display "Saving data and exiting..."
    call saveGraphData(graph)
    display farewell message with beautified border
    close all GUI windows
    release system resources
    terminate application
end

function backupData()
start
    timestamp ← get current date and time
    backupFileName ← "graph_backup_" + timestamp + ".txt"
    copy current graph data to backupFileName
    display "Backup created: " + backupFileName
end
```
