// Keeps the APK size and SHA-256 on the download section in step with the release file.
(function () {
  'use strict';
  var line = document.getElementById('apk-detail');
  var shaEl = document.getElementById('apk-sha');
  if (!line || !shaEl) return;

  fetch('latest.json', { cache: 'no-store' }).then(function (r) {
    if (!r.ok) throw new Error('no file');
    return r.json();
  }).then(function (d) {
    if (!d || !d.tag || !d.sha256) return;
    var parts = ['Latest APK: ' + d.tag];
    if (d.size) {
      var bytes = Number(d.size).toLocaleString('en-IN') + ' bytes';
      parts.push(bytes + ' (' + (d.size / 1048576).toFixed(1) + ' MB)');
    }
    parts.push('Android 7.0 or newer');
    line.textContent = '';
    line.appendChild(document.createTextNode(parts.join(' \u00b7 ')));
    line.appendChild(document.createElement('br'));
    line.appendChild(document.createTextNode('SHA-256: '));
    shaEl.textContent = d.sha256;
    line.appendChild(shaEl);
  }).catch(function () {
    // Keep the published values already on the page.
  });
})();
