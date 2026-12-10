document.getElementById("format-select").addEventListener("change", (e) => {
    const qualitySelect = document.getElementById("quality-select");
    qualitySelect.style.display = e.target.value === "MP4" ? "block" : "none";
})

document.getElementById("download-form").addEventListener("submit",
    async (event) => {event.preventDefault();
        const url = document.getElementById("url-input").value;
        const format = document.getElementById("format-select").value;
        const quality = document.getElementById("quality-select").value;

        const response = await fetch("/api/downloads", {method: "POST",
            headers: {"Content-Type": "application/json" }, body:JSON.stringify({ url, format, quality }) });

        const data = await response.json();

        if (!response.ok) {
            document.getElementById("error-box").innerHTML = data.erro;
        } else {
            document.getElementById("url-input").value = "";
            document.getElementById("error-box").innerText = "";

            const qualityLabel = !data.quality || data.quality === "BEST" ? "MAXIMA" : data.quality.replace("P", "") + "p";
            const qualityBadge = data.format === "MP4" ? `<span class="badge">${qualityLabel}</span>` : "";

            document.getElementById("tasks-container").insertAdjacentHTML("afterbegin",`
            <div id="task-${data.id}" class="task-card">
                <img class="task-thumb" src="" alt="thumbnail" style="display: none;">
                <div class="task-info">
                    <h3 class="task-title">${data.url}</h3>
                    <div class="task-badges">
                        <span class="badge">${data.format}</span>
                        ${qualityBadge}
                        <span class="badge duration-badge" style="display: none;"></span>
                        <span class="badge size-badge" style="display: none;"></span>
                    </div>
                <p class="status-text">Status: PENDENTE (0%)</p>
                <div class="progress-bg">
                    <div class="progress-bar" style="width: 0%"></div>
                </div>
                </div>
            </div>
            `);
            monitorarTarefa(data.id);
        }
});

function monitorarTarefa(id) {
    const intervalo = setInterval(async() => {
        const res = await fetch(`/api/downloads/${id}`);
        const task = await res.json();

        const card = document.getElementById(`task-${id}`);
        const statusText = card.querySelector(".status-text");
        const bar = card.querySelector(".progress-bar");

        if (task.title) {
            card.querySelector(".task-title").innerText = task.title;
        }
        if (task.thumbnailUrl) {
            const thumb = card.querySelector(".task-thumb");
            thumb.src = task.thumbnailUrl;
            thumb.style.display = "block";
        }
        if (task.duration) {
            const durBadge = card.querySelector(".duration-badge");
            durBadge.innerText = `⏱ ${task.duration}`;
            durBadge.style.display = "inline-block";
        }
        if (task.fileSize) {
            const sizeBadge = card.querySelector(".size-badge");
            sizeBadge.innerText = `💾 ${task.fileSize}`;
            sizeBadge.style.display ="inline-block";
        }

        bar.style.width = `${task.progress}%`;

        if (task.status === "CONCLUIDO") {
            statusText.innerText = "Concluído! (100%)";
            card.querySelector(".task-info").insertAdjacentHTML("beforeend", `
                <a href="/api/downloads/${id}/file" class="download-btn">Baixar Arquivo</a>
            `);
            clearInterval(intervalo);
        } else if (task.status === "ERRO") {
            statusText.innerText = `ERRO: ${task.errorMessage}`;
            clearInterval(intervalo);
        } else {
            statusText.innerText = `Status: ${task.status} (${task.progress.toFixed(1)}%)`;
        }

    }, 1000);
}

