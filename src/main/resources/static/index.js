
/* Switching view logic */
const homeView = document.getElementById('home-view');
const dashView = document.getElementById('dashboard-view');

const homeBtn = document.getElementById('overview-btn');
const dashBtn = document.getElementById('metrics-btn');

homeBtn.addEventListener('click', homeViewSwitch);
dashBtn.addEventListener('click', dashBoardViewSwitch);

function homeViewSwitch(){
    dashView.classList.add('hidden');
    homeView.classList.remove('hidden');
}

function dashBoardViewSwitch(){
    homeView.classList.add('hidden');
    dashView.classList.remove('hidden');
}

const dot = document.getElementById('status-dot');
const statusText = document.getElementById('status-text');


// Function responsible for displaying system data
function updateUi(data){
    // Finding metric
    const cpuLoad = data.find(m => m.name === "CPU Load");
    const ramUsage = data.find(m => m.name === "RAM Usage");

    // Sending the values to HTML
    if(cpuLoad){
        document.getElementById('cpu-value').innerText = cpuLoad.value.toFixed(2);
    }
    if(ramUsage){
        document.getElementById('ram-value').innerText = ramUsage.value.toFixed(2);
    }
}

// Function responsible for fetching system data
async function fetchSystemData(){
    try{
        //Waiting for the server to respond
        const response = await fetch('http://localhost:8080/metrics');
        if (!response.ok) throw new Error("Server error"); // Verifying if the server sent 200 OK

        // Waiting for the response to be transformed into a JSON object
        const data = await response.json();

        dot.className = 'dot-online';
        statusText.innerText = 'System Connected';

        updateUi(data);
    } catch(error){
        dot.className = 'dot-offline';
        statusText.innerText = 'Connection Lost';

        // Show "--" as values
        document.getElementById('cpu-value').innerText = '--';
        document.getElementById('ram-value').innerText = '--';
    }
}

// Automate fetch function call to trigger every second
fetchSystemData();
setInterval(fetchSystemData, 1000); // Set 1 sec interval