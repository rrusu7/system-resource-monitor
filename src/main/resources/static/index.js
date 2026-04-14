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

    homeBtn.classList.add('active');
    dashBtn.classList.remove('active');
}

function dashBoardViewSwitch(){
    homeView.classList.add('hidden');
    dashView.classList.remove('hidden');

    dashBtn.classList.add('active');
    homeBtn .classList.remove('active');
}

    homeBtn.classList.add('active');

const dot = document.getElementById('status-dot');
const statusText = document.getElementById('status-text');

// Logic for Chart.js management
const charts = {};

function createChart(canvasId, label, color) {
    const ctx = document.getElementById(canvasId).getContext('2d');
    return new Chart(ctx, {
        type: 'line',
        data: {
            labels: [],
            datasets: [{
                label: label,
                data: [],
                borderColor: color,
                backgroundColor: color + '22',
                fill: true,
                tension: 0,
                pointRadius: 0
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                y: { beginAtZero: true, max: 100 }
            },
        }
    });
}

// Initialize charts
charts.cpu = createChart('cpuChart', 'CPU Load (%)', '#2ecc71');
charts.ram = createChart('ramChart', 'RAM Usage (%)', '#3498db');

// Function for gauges initialization
function initGauge(canvasId, color) {
    const ctx = document.getElementById(canvasId).getContext('2d');
    return new Chart(ctx, {
        type: 'doughnut',
        data: {
            datasets: [{
                data: [0, 100],
                backgroundColor: [color, '#2a2a2a'],
                borderWidth: 0,
            }]
        },
        options: {
            cutout: '85%',
            circumference: 180, // Limit to obtain a semi-circle
            rotation: 270, // Opening facing down
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { display: false }, // No legend
                tooltip: { enabled: false } // No tooltip
            }
        }
    });
}

charts.cpuGauge = initGauge('cpuGaugeChart', '#2ecc71'); // Green
charts.ramGauge = initGauge('ramGaugeChart', '#3498db'); // Blue
charts.diskGauge = initGauge('diskGaugeChart', '#f1c40f');

function updateChartData(chart, value) {
    const now = new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' });
    chart.data.labels.push(now);
    chart.data.datasets[0].data.push(value);

    if (chart.data.labels.length > 15) {
        chart.data.labels.shift();
        chart.data.datasets[0].data.shift();
    }
    chart.update('none');
}

// Function responsible for displaying system data
function updateUi(data){
    // Extract metrics
    const cpuLoad = data.find(m => m.name === "CPU Load");
    const ramUsage = data.find(m => m.name === "RAM Usage");
    const diskUsage = data.find(m => m.name === "Disk Usage");
    const processes = data.find(m => m.name === "Processes");
    const threads = data.find(m => m.name === "Threads");

    // Sending the values to HTML
    if(cpuLoad){
        const val = cpuLoad.value;

        // Update CPU Gauge
        if(document.getElementById('cpu-gauge-value')) {
            document.getElementById('cpu-gauge-value').innerText = val.toFixed(1);
        }
        if(charts.cpuGauge) {
            charts.cpuGauge.data.datasets[0].data = [val, 100 - val];
            charts.cpuGauge.update('none');
        }

        updateChartData(charts.cpu, val);
    }

    // Update RAM
    if(ramUsage){
        const val = ramUsage.value;

        // Update RAM Gauge
        if(document.getElementById('ram-gauge-value')) {
            document.getElementById('ram-gauge-value').innerText = val.toFixed(1);
        }
        if(charts.ramGauge) {
            charts.ramGauge.data.datasets[0].data = [val, 100 - val];
            charts.ramGauge.update('none');
        }

        updateChartData(charts.ram, val);
    }

    // Update disk
    if (diskUsage) {
        const val = diskUsage.value;
        if (document.getElementById('disk-gauge-value')) {
            document.getElementById('disk-gauge-value').innerText = val.toFixed(1);
        }
        if (charts.diskGauge) {
            charts.diskGauge.data.datasets[0].data = [val, 100 - val];
            charts.diskGauge.update('none');
        }
    }

    // Update summary cards
    const procEl = document.getElementById('process-count');
    const threadEl = document.getElementById('thread-count');

    if (processes && procEl) {
        procEl.innerText = Math.round(processes.value);
    }
    if (threads && threadEl) {
        threadEl.innerText = Math.round(threads.value);
    }
}

// Function responsible for fetching system data
async function fetchSystemData(){
    try{
        //Waiting for the server to respond
        const response = await fetch('http://localhost:8080/api/metrics');
        if (!response.ok) throw new Error("Server error"); 

        // Waiting for the response to be transformed into a JSON object
        const data = await response.json();

        dot.className = 'dot-online';
        statusText.innerText = 'System Connected';

        updateUi(data);
    } catch(error){
        dot.className = 'dot-offline';
        statusText.innerText = 'Connection Lost';

        console.warn("Could not connect to backend metrics.");
    }
}

/* Logic for fetching static system info once at startup */
async function fetchStaticInfo(){
    try {
        const response = await fetch('http://localhost:8080/api/info'); // Fixed typo from 'respones'
        if (!response.ok) throw new Error("Info fetch failed");

        const data = await response.json();

        // OS and CPU mapping
        document.getElementById('os-info').innerText = `${data.osName} (${data.osVersion})`;

        document.getElementById('cpu-info').innerText = `${data.processorName}`;

        // Cores and RAM mapping
        document.getElementById('cores-info').innerText = `${data.physicalCores} Cores / ${data.logicalCores} Threads`;

        const ramGB = (data.totalRam / (1024 ** 3)).toFixed(2);
        document.getElementById('ram-info').innerText = `${ramGB} GB`;

        // Runtime and Uptime mapping
        document.getElementById('java-info').innerText = data.javaVersion;
        document.getElementById('start-time-info').innerText = data.serverStartTime;

    } catch (error) {
        console.error("Error fetching static info:", error);
    }
}

// Call fetch static info function at the startup once
fetchStaticInfo();

// Automate fetch function call to trigger every second
fetchSystemData();
setInterval(fetchSystemData, 1000);