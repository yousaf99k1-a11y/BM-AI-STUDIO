<!DOCTYPE html>
<html lang="ur">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>BM AI STUDIO</title>
  <style>
    * { box-sizing: border-box; margin: 0; padding: 0; font-family: system-ui, -apple-system, sans-serif; }
    body { background: #0b0e17; color: #ffffff; padding: 14px; }
    .header {
      background: linear-gradient(135deg, #2b4eff, #7a28ff);
      padding: 16px;
      border-radius: 16px;
      margin-bottom: 14px;
    }
    .header-top { display: flex; justify-content: space-between; align-items: center; }
    .title { font-size: 20px; font-weight: 800; letter-spacing: 0.5px; }
    .subtitle { font-size: 12px; opacity: 0.9; margin-top: 4px; }
    .badges { display: flex; gap: 8px; margin-top: 12px; flex-wrap: wrap; }
    .badge {
      background: rgba(255, 255, 255, 0.2);
      padding: 6px 12px;
      border-radius: 20px;
      font-size: 12px;
      font-weight: 700;
    }
    .badge.admin { background: #10b981; color: #052e16; }
    .tabs { display: flex; gap: 8px; margin-bottom: 14px; }
    .tab {
      flex: 1;
      text-align: center;
      padding: 10px 6px;
      background: #171c2c;
      border-radius: 12px;
      font-size: 13px;
      font-weight: 700;
      cursor: pointer;
      border: 1px solid #262e45;
    }
    .tab.active { background: #2563eb; border-color: #3b82f6; }
    .card {
      background: #141927;
      border: 1px solid #232b42;
      border-radius: 16px;
      padding: 15px;
      margin-bottom: 14px;
    }
    label { display: block; font-size: 13px; font-weight: 600; margin-bottom: 6px; color: #cbd5e1; }
    input[type="text"], textarea {
      width: 100%;
      background: #0d111c;
      border: 1px solid #2c3654;
      color: #fff;
      padding: 11px;
      border-radius: 10px;
      font-size: 14px;
      margin-bottom: 12px;
    }
    textarea { min-height: 85px; resize: vertical; }
    .file-box {
      border: 1px dashed #4f46e5;
      padding: 12px;
      border-radius: 10px;
      text-align: center;
      margin-bottom: 12px;
      background: #101524;
    }
    .preview-img {
      width: 80px;
      height: 80px;
      object-fit: cover;
      border-radius: 12px;
      margin-top: 8px;
      border: 2px solid #3b82f6;
      display: none;
    }
    .btn {
      width: 100%;
      padding: 13px;
      border: none;
      border-radius: 12px;
      font-size: 15px;
      font-weight: 700;
      cursor: pointer;
      color: #fff;
      background: linear-gradient(90deg, #2563eb, #7c3aed);
      margin-top: 4px;
    }
    .btn.secondary { background: #1e293b; border: 1px solid #334155; margin-top: 8px; font-size: 13px; }
    .btn:disabled { opacity: 0.6; cursor: not-allowed; }
    .series-status {
      background: #1a2236;
      padding: 12px;
      border-radius: 12px;
      margin-bottom: 12px;
      border-left: 4px solid #8b5cf6;
    }
    .video-output {
      display: none;
      margin-top: 14px;
      background: #0d111c;
      border: 1px solid #3b82f6;
      border-radius: 14px;
      padding: 14px;
    }
    .video-frame {
      width: 100%;
      height: 190px;
      background: #000;
      border-radius: 10px;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      position: relative;
      overflow: hidden;
      margin: 10px 0;
    }
    .video-frame img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      opacity: 0.75;
    }
    .video-overlay {
      position: absolute;
      text-align: center;
      padding: 10px;
      background: rgba(0,0,0,0.65);
      border-radius: 10px;
    }
    .plan-card {
      background: #1a2236;
      border: 1px solid #2e3a59;
      border-radius: 12px;
      padding: 12px;
      margin-bottom: 10px;
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    .price-tag {
      background: #2563eb;
      padding: 6px 12px;
      border-radius: 8px;
      font-weight: 800;
      font-size: 14px;
    }
    .hidden { display: none; }
  </style>
</head>
<body>

  <div class="header">
    <div class="header-top">
      <div>
        <div class="title">BM AI STUDIO</div>
        <div class="subtitle">Cartoon Character Series & Video Generator</div>
      </div>
      <span class="badge admin" id="modeBadge" onclick="toggleMode()">Owner: Unlimited</span>
    </div>
    <div class="badges">
      <span class="badge" id="creditBadge">Credits: Unlimited (Admin)</span>
      <span class="badge" id="epBadge">Episode: 1 / 100</span>
    </div>
  </div>

  <div class="tabs">
    <div class="tab active" onclick="switchTab('studio', this)">Video Studio</div>
    <div class="tab" onclick="switchTab('history', this)">Saved Episodes</div>
    <div class="tab" onclick="switchTab('plans', this)">Plans (Rs. 50-100)</div>
  </div>

  <!-- TAB 1: ONE-CLICK VIDEO STUDIO -->
  <div id="tab-studio">
    <div class="card">
      <div class="series-status" id="seriesInfo">
        <strong>Active Series:</strong> <span id="activeSeriesName">New Series (Not Started)</span><br>
        <small style="color:#94a3b8;" id="lastSummary">Character ki photo aur pehli story likh kar start karein.</small>
      </div>

      <label>1. Character Picture Select Karein (Permanent Memory)</label>
      <div class="file-box">
        <input type="file" id="charImgInput" accept="image/*" onchange="handleImageUpload(event)" style="color:#cbd5e1; font-size:13px;" />
        <br>
        <img id="charPreview" class="preview-img" alt="Character" />
      </div>

      <label>2. Series / Character Name</label>
      <input type="text" id="seriesName" placeholder="Maslan: Golden Sheru" />

      <label>3. Story Idea / Aaj ka Scene (Agli baar khali chhor sakte hain)</label>
      <textarea id="storyPrompt" placeholder="Pehli baar story likhein. Agle din sirf Generate dabane par pichli story se agla episode khud ban jayega..."></textarea>

      <button class="btn" id="generateBtn" onclick="generateEpisodeVideo()">GO / GENERATE EPISODE VIDEO</button>
      <button class="btn secondary" onclick="resetSeries()">New Series Shuru Karein (Reset)</button>

      <!-- VIDEO RESULT BOX -->
      <div class="video-output" id="videoOutput">
        <div style="display:flex; justify-content:space-between; align-items:center;">
          <strong id="outEpTitle" style="color:#60a5fa;">Episode 1 Ready!</strong>
          <span style="font-size:12px; color:#10b981;">✔ Saved in Series</span>
        </div>
        <div class="video-frame">
          <img id="outCharImg" src="" alt="Scene" />
          <div class="video-overlay">
            <div style="font-size:14px; font-weight:700;" id="outSceneCaption">Generating Video Scene...</div>
            <div style="font-size:11px; color:#cbd5e1; margin-top:4px;">▶ Playing Cartoon Preview</div>
          </div>
        </div>
        <p id="outFullScript" style="font-size:13px; color:#e2e8f0; line-height:1.5; margin-bottom:10px;"></p>
        <button class="btn" style="background:#059669;" onclick="prepareNextDay()">Agle Din ka Episode Tayyar Karein (+1)</button>
      </div>
    </div>
  </div>

  <!-- TAB 2: SAVED EPISODES -->
  <div id="tab-history" class="hidden">
    <div class="card">
      <h3 style="margin-bottom:10px; font-size:16px;">Series History (1 - 100 Episodes)</h3>
      <div id="episodeList" style="font-size:13px; color:#cbd5e1;">Abhi tak koi episode generate nahi hua.</div>
    </div>
  </div>

  <!-- TAB 3: CUSTOMER PLANS (RS 50 - RS 100 ONLY) -->
  <div id="tab-plans" class="hidden">
    <div class="card">
      <h3 style="margin-bottom:6px; font-size:16px;">Customer Rates (Rs. 50 - Rs. 100)</h3>
      <p style="font-size:12px; color:#94a3b8; margin-bottom:12px;">Admin account par sab kuch Free hai. Customers ke liye maximum rate Rs. 100 rakha gaya hai:</p>

      <div class="plan-card">
        <div>
          <strong>Starter Pack</strong><br>
          <small style="color:#94a3b8;">10 Cartoon Video Episodes</small>
        </div>
        <div class="price-tag">Rs. 50</div>
      </div>

      <div class="plan-card">
        <div>
          <strong>Standard Pack</strong><br>
          <small style="color:#94a3b8;">20 Cartoon Video Episodes</small>
        </div>
        <div class="price-tag">Rs. 75</div>
      </div>

      <div class="plan-card">
        <div>
          <strong>Max Series Pack</strong><br>
          <small style="color:#94a3b8;">35 Cartoon Video Episodes (Max Rate)</small>
        </div>
        <div class="price-tag">Rs. 100</div>
      </div>

      <p style="font-size:12px; color:#cbd5e1; margin-top:10px;">
        <strong>Payment Methods:</strong> Easypaisa, JazzCash, NayaPay, Raast
      </p>
    </div>
  </div>

  <script>
    let isAdmin = true;
    let customerCredits = 10;
    let seriesData = JSON.parse(localStorage.getItem('bm_series_data')) || {
      name: '',
      image: '',
      currentEp: 1,
      episodes: []
    };

    function initApp() {
      if (seriesData.name) {
        document.getElementById('seriesName').value = seriesData.name;
        document.getElementById('activeSeriesName').innerText = seriesData.name + " (Episode " + seriesData.currentEp + "/100)";
      }
      if (seriesData.image) {
        const img = document.getElementById('charPreview');
        img.src = seriesData.image;
        img.style.display = 'inline-block';
      }
      if (seriesData.episodes.length > 0) {
        const last = seriesData.episodes[seriesData.episodes.length - 1];
        document.getElementById('lastSummary').innerText = "Pichla Episode (" + last.ep + "): " + last.text.substring(0, 75) + "...";
      }
      updateBadges();
      renderHistory();
    }

    function toggleMode() {
      isAdmin = !isAdmin;
      updateBadges();
    }

    function updateBadges() {
      const modeBadge = document.getElementById('modeBadge');
      const creditBadge = document.getElementById('creditBadge');
      const epBadge = document.getElementById('epBadge');
      epBadge.innerText = "Episode: " + seriesData.currentEp + " / 100";

      if (isAdmin) {
        modeBadge.innerText = "Owner: Unlimited";
        modeBadge.style.background = "#10b981";
        creditBadge.innerText = "Credits: Unlimited (Admin)";
      } else {
        modeBadge.innerText = "Customer View";
        modeBadge.style.background = "#f59e0b";
        creditBadge.innerText = "Credits: " + customerCredits;
      }
    }

    function switchTab(tabName, el) {
      document.querySelectorAll('.tab').forEach(t => t.classList.remove('active'));
      el.classList.add('active');
      document.getElementById('tab-studio').classList.add('hidden');
      document.getElementById('tab-history').classList.add('hidden');
      document.getElementById('tab-plans').classList.add('hidden');
      document.getElementById('tab-' + tabName).classList.remove('hidden');
    }

    function handleImageUpload(event) {
      const file = event.target.files[0];
      if (!file) return;
      const reader = new FileReader();
      reader.onload = function(e) {
        seriesData.image = e.target.result;
        const img = document.getElementById('charPreview');
        img.src = seriesData.image;
        img.style.display = 'inline-block';
        saveSeries();
      };
      reader.readAsDataURL(file);
    }

    function generateEpisodeVideo() {
      const nameInput = document.getElementById('seriesName').value.trim();
      const promptInput = document.getElementById('storyPrompt').value.trim();

      if (!seriesData.image) {
        alert("Pehle character ki picture select karein!");
        return;
      }
      if (!nameInput && !seriesData.name) {
        alert("Series ya character ka naam likhein!");
        return;
      }
      if (!isAdmin && customerCredits <= 0) {
        alert("Credits khatam ho gaye hain. Rs. 50 se Rs. 100 wala plan lein.");
        return;
      }
      if (seriesData.currentEp > 100) {
        alert("Is series ke 100 episodes mukammal ho chuke hain!");
        return;
      }

      const btn = document.getElementById('generateBtn');
      btn.disabled = true;
      btn.innerText = "Video Ban Rahi Hai... Intezar Karein";

      if (nameInput) seriesData.name = nameInput;

      setTimeout(() => {
        const epNum = seriesData.currentEp;
        let generatedStory = "";

        if (epNum === 1) {
          generatedStory = promptInput
            ? `${seriesData.name} ki kahani shuru hoti hai: ${promptInput}. Pehle din ${seriesData.name} ne apne naye safar ka aaghaz kiya.`
            : `${seriesData.name} jungle mein ek naye mission par nikalta hai aur apne doston ke sath mil kar pehla qadam uthata hai.`;
        } else {
          const prev = seriesData.episodes[seriesData.episodes.length - 1];
          generatedStory = promptInput
            ? `Episode ${epNum - 1} ke baad ab kahani aage badhti hai: ${promptInput}. ${seriesData.name} ne is naye marhale ko bhi kamyabi se paar kiya.`
            : `Pichle episode (${epNum - 1}) ke waqiye ke baad agle din ${seriesData.name} ko ek naya raaz milta hai aur kahani agle mod par pohanch jati hai.`;
        }

        seriesData.episodes.push({
          ep: epNum,
          text: generatedStory,
          date: new Date().toLocaleDateString()
        });

        if (!isAdmin) customerCredits -= 1;

        document.getElementById('outEpTitle').innerText = `${seriesData.name} - Episode ${epNum} / 100`;
        document.getElementById('outCharImg').src = seriesData.image;
        document.getElementById('outSceneCaption').innerText = `${seriesData.name} | Episode ${epNum} Video Scene`;
        document.getElementById('outFullScript').innerText = generatedStory;
        document.getElementById('videoOutput').style.display = 'block';

        seriesData.currentEp = epNum + 1;
        saveSeries();
        updateBadges();
        renderHistory();

        document.getElementById('activeSeriesName').innerText = `${seriesData.name} (Next: Episode ${seriesData.currentEp}/100)`;
        document.getElementById('lastSummary').innerText = "Aakhri Episode (" + epNum + "): " + generatedStory.substring(0, 75) + "...";
        document.getElementById('storyPrompt').value = "";

        btn.disabled = false;
        btn.innerText = "GO / GENERATE EPISODE VIDEO";
      }, 1200);
    }

    function prepareNextDay() {
      document.getElementById('videoOutput').style.display = 'none';
      window.scrollTo({ top: 0, behavior: 'smooth' });
    }

    function renderHistory() {
      const list = document.getElementById('episodeList');
      if (seriesData.episodes.length === 0) {
        list.innerHTML = "Abhi tak koi episode generate nahi hua.";
        return;
      }
      list.innerHTML = seriesData.episodes.slice().reverse().map(item => `
        <div style="background:#0d111c; padding:10px; border-radius:10px; margin-bottom:8px; border-left:3px solid #2563eb;">
          <strong>Episode ${item.ep}</strong> <small style="color:#94a3b8;">(${item.date})</small>
          <p style="margin-top:4px; color:#e2e8f0;">${item.text}</p>
        </div>
      `).join('');
    }

    function saveSeries() {
      localStorage.setItem('bm_series_data', JSON.stringify(seriesData));
    }

    function resetSeries() {
      if (confirm("Kya aap purani series khatam kar ke nayi series shuru karna chahte hain?")) {
        localStorage.removeItem('bm_series_data');
        seriesData = { name: '', image: '', currentEp: 1, episodes: [] };
        location.reload();
      }
    }

    initApp();
  </script>
</body>
</html>
