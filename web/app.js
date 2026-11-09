const $ = s => document.querySelector(s);
const $$ = s => document.querySelectorAll(s);
let stats = { tx: 0, sent: 0, lost: 0, retrans: 0 };

function nav(page) {
    $$('.page').forEach(x => x.classList.toggle('active', x.id === page));
    $$('.nav').forEach(x => x.classList.toggle('active', x.dataset.page === page));
    const titles = {
        dashboard: 'Network Dashboard',
        transaction: 'Send Transaction',
        network: 'Network Test',
        packets: 'Packet Monitor',
        history: 'Transaction History',
        security: 'Security Center'
    };
    $('#pageTitle').textContent = titles[page] || 'Network Dashboard';
    window.scrollTo({ top: 0, behavior: 'smooth' });

    if (page === 'security') {
        loadSecuritySummary();
        loadSecurityEvents();
    }
}

$$('.nav').forEach(b => b.onclick = () => nav(b.dataset.page));
$$('[data-goto]').forEach(b => b.onclick = () => nav(b.dataset.goto));

function formBody(form) {
    return new URLSearchParams(new FormData(form)).toString();
}

function showToast(t) {
    const x = $('#toast');
    x.textContent = t;
    x.classList.add('show');
    setTimeout(() => x.classList.remove('show'), 2800);
}

function renderLogs(lines) {
    return (lines || []).join('\n');
}

function updateMetrics() {
    $('#mTx').textContent = stats.tx;
    $('#mSent').textContent = stats.sent;
    $('#mLost').textContent = stats.lost;
    $('#mRetrans').textContent = stats.retrans;
}

function esc(s) {
    return String(s ?? '').replace(/[&<>'"]/g, c => ({
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        "'": '&#39;',
        '"': '&quot;'
    }[c]));
}

// -------------------------------------------------------------
// TRANSACTION FORM
// -------------------------------------------------------------
$('#txForm').addEventListener('submit', async e => {
    e.preventDefault();
    $('#txStatus').textContent = 'TRANSMITTING';
    $('#txStatus').className = 'badge orange';
    $('#txLog').textContent = 'Starting secure transmission...';

    try {
        const r = await fetch('/api/transaction', {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: formBody(e.target)
        });
        const d = await r.json();
        if (!r.ok) throw new Error(d.error || 'Transaction failed');

        stats.tx++;
        stats.sent += d.sent;
        stats.lost += d.lost;
        stats.retrans += d.retransmissions;
        updateMetrics();

        $('#txStatus').textContent = 'SUCCESS';
        $('#txStatus').className = 'badge green';
        $('#txLog').textContent = renderLogs(d.logs);

        $('#packetBadge').textContent = 'TRANSMISSION COMPLETE';
        $('#packetBadge').className = 'badge green';
        $('#packetBody').innerHTML = d.packetsTable.map(r => `
            <tr>
                <td>${esc(r[0])}</td>
                <td><code>${esc(r[1])}</code></td>
                <td>${esc(r[2])}</td>
                <td><span class="badge ${r[3] === 'RECEIVED' ? 'green' : 'orange'}">${esc(r[3])}</span></td>
                <td>${esc(r[4])}</td>
            </tr>
        `).join('');

        $('#dashRoute').textContent = `${d.route}  •  cost ${d.routeCost}`;

        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${new Date().toLocaleTimeString()}</td>
            <td>${esc(d.transactionId)}</td>
            <td>${esc(d.branch)}</td>
            <td>${esc(d.account)}</td>
            <td>₹${Number(d.amount).toLocaleString('en-IN', { minimumFractionDigits: 2 })}</td>
            <td>${esc(d.type)}</td>
            <td><span class="badge green">SUCCESS</span></td>
        `;
        if ($('#historyBody .empty')) $('#historyBody').innerHTML = '';
        $('#historyBody').prepend(row);

        $('#txMessage').textContent = `Success • ${d.packets} packets • ${d.congestion} congestion • ${d.packetLoss}% loss`;
        showToast('Transaction transmitted successfully');

        // Refresh security metrics in background as this transaction was audited
        loadSecuritySummary();
    } catch (err) {
        $('#txStatus').textContent = 'ERROR';
        $('#txStatus').className = 'badge';
        $('#txLog').textContent = err.message;
        $('#txMessage').textContent = err.message;
        showToast(err.message);
    }
});

// -------------------------------------------------------------
// NETWORK TEST FORM
// -------------------------------------------------------------
$('#netForm').addEventListener('submit', async e => {
    e.preventDefault();
    $('#netBadge').textContent = 'RUNNING';
    $('#netBadge').className = 'badge orange';

    try {
        const r = await fetch('/api/network-test', {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: formBody(e.target)
        });
        const d = await r.json();
        if (!r.ok) throw new Error(d.error || 'Network test failed');

        $('#nSent').textContent = d.sent;
        $('#nRecv').textContent = d.received;
        $('#nLost').textContent = d.lost;
        $('#nRet').textContent = d.retransmissions;
        $('#netBadge').textContent = d.congestion + ' CONGESTION';
        $('#netBadge').className = 'badge ' + (d.congestion === 'LOW' ? 'green' : 'orange');
        $('#netLog').textContent = renderLogs(d.logs);
        showToast('Network simulation completed');
    } catch (err) {
        $('#netLog').textContent = err.message;
        $('#netBadge').textContent = 'ERROR';
    }
});

// -------------------------------------------------------------
// SECURITY CENTER & IDS ENGINE INTEGRATION
// -------------------------------------------------------------
async function loadSecuritySummary() {
    try {
        const r = await fetch('/api/security/summary');
        if (!r.ok) return;
        const d = await r.json();
        renderSecuritySummary(d);
    } catch (e) {
        console.error('Failed to load security summary', e);
    }
}

function renderSecuritySummary(d) {
    if (!d) return;
    if ($('#secTotalEvents')) $('#secTotalEvents').textContent = d.totalEvents ?? 0;
    if ($('#secAttacks')) $('#secAttacks').textContent = d.totalAttacks ?? 0;
    if ($('#secCritical')) $('#secCritical').textContent = d.criticalSeverity ?? 0;
    if ($('#secHigh')) $('#secHigh').textContent = d.highSeverity ?? 0;
    if ($('#secMedium')) $('#secMedium').textContent = d.mediumSeverity ?? 0;
    if ($('#eventHistoryBadge')) $('#eventHistoryBadge').textContent = (d.totalEvents ?? 0) + ' EVENTS';

    const alerts = d.recentAlerts || [];
    if ($('#alertCountBadge')) $('#alertCountBadge').textContent = alerts.length + ' ALERTS';

    const container = $('#alertsContainer');
    if (container) {
        if (alerts.length === 0) {
            container.innerHTML = '<div class="empty">No security alerts triggered yet.</div>';
        } else {
            container.innerHTML = alerts.map(a => `
                <div class="alert-card ${a.severity === 'MEDIUM' ? 'medium' : ''}">
                    <div class="alert-head">
                        <strong>${esc(a.attackType)} &bull; ${esc(a.source)}</strong>
                        <span class="badge ${a.severity === 'MEDIUM' ? 'orange' : 'red'}">${esc(a.severity)}</span>
                    </div>
                    <p>${esc(a.description)}</p>
                    <div class="alert-time">${esc(a.timestamp)} &bull; Trigger: ${esc(a.triggerEventId)}</div>
                </div>
            `).join('');
        }
    }
}

async function loadSecurityEvents(limit = 100) {
    try {
        const r = await fetch(`/api/security/events?limit=${limit}`);
        if (!r.ok) return;
        const d = await r.json();
        const events = d.events || [];
        renderSecurityEvents(events);
    } catch (e) {
        console.error('Failed to load security events', e);
    }
}

function renderSecurityEvents(events) {
    const body = $('#secEventsBody');
    if (!body) return;

    if (!events || events.length === 0) {
        body.innerHTML = '<tr><td colspan="9" class="empty">No security events logged yet. Run a simulation or banking transaction.</td></tr>';
        return;
    }

    body.innerHTML = events.map(e => {
        const isFlagged = e.detectionStatus === 'FLAGGED';
        const hasSev = e.alertSeverity && e.alertSeverity !== 'NONE';
        const sevClass = (e.alertSeverity === 'CRITICAL' || e.alertSeverity === 'HIGH')
            ? 'red'
            : (e.alertSeverity === 'MEDIUM' ? 'orange' : 'blue');

        return `
            <tr>
                <td><code>${esc(e.eventId)}</code></td>
                <td><small>${esc(e.timestamp)}</small></td>
                <td><b>${esc(e.source || e.sourceIdentifier)}</b></td>
                <td><span class="badge ${isFlagged ? 'orange' : 'blue'}">${esc(e.eventType)}</span></td>
                <td>${esc(e.destination)}</td>
                <td>${e.destinationPort > 0 ? e.destinationPort : '-'}</td>
                <td><span class="badge ${isFlagged ? 'red' : 'green'}">${esc(e.detectionStatus)}</span></td>
                <td>${hasSev ? `<span class="badge ${sevClass}">${esc(e.alertSeverity)}</span>` : '<span style="color:var(--muted)">NONE</span>'}</td>
                <td><small>${esc(hasSev && e.alertDescription ? e.alertDescription : (e.details || e.alertDescription))}</small></td>
            </tr>
        `;
    }).join('');
}

// Attach simulation button click handlers
$$('.sim-btn').forEach(btn => {
    btn.addEventListener('click', async () => {
        const scenario = btn.dataset.sim;
        const out = $('#simOutput');
        out.textContent = `Running controlled simulation for ${scenario}... Generating synthetic events...`;

        try {
            const r = await fetch('/api/security/simulate', {
                method: 'POST',
                headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                body: `scenario=${encodeURIComponent(scenario)}`
            });
            const data = await r.json();
            if (!r.ok) throw new Error(data.error || 'Simulation failed');

            // Render output details directly from API response
            const detected = data.detectionStatus === 'ATTACK_DETECTED';
            const statusBadge = detected ? '⚠️ ATTACK DETECTED' : '✓ NORMAL TRAFFIC';
            const sevBadge = data.alertSeverity && data.alertSeverity !== 'NONE'
                ? `[Severity: ${data.alertSeverity}]`
                : '[Severity: NONE]';

            out.innerHTML = `
                <b>${statusBadge}</b> &bull; Scenario: <code>${esc(data.scenario)}</code> &bull; Source: <code>${esc(data.sourceIdentifier || data.source)}</code> &bull; ${sevBadge}<br>
                <span><b>Events Generated:</b> ${data.eventsCount} | <b>Attacks Flagged:</b> ${data.attacksDetected} | <b>Event ID:</b> ${esc(data.eventId || '-')}</span><br>
                <span style="color:${detected ? 'var(--red)' : 'var(--green)'};">${esc(data.alertDescription)}</span>
            `;

            if (data.summary) {
                renderSecuritySummary(data.summary);
            } else {
                loadSecuritySummary();
            }

            loadSecurityEvents();

            if (detected) {
                showToast(`⚠️ IDS Alert: ${data.alertDescription || data.scenario}`);
            } else {
                showToast('✓ Normal traffic simulated - 0 threats detected');
            }
        } catch (err) {
            out.textContent = `Simulation Error: ${err.message}`;
            showToast(`Error: ${err.message}`);
        }
    });
});

if ($('#btnRefreshSecurity')) {
    $('#btnRefreshSecurity').addEventListener('click', () => {
        loadSecuritySummary();
        loadSecurityEvents();
        showToast('Security data refreshed');
    });
}

// -------------------------------------------------------------
// INITIALIZATION
// -------------------------------------------------------------
fetch('/api/health')
    .then(r => r.json())
    .then(d => {
        loadSecuritySummary();
    })
    .catch(() => showToast('Server is not reachable. Start WebServer first.'));

updateMetrics();
