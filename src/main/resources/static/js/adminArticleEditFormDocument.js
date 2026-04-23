const fileInput = document.getElementById('fileInput');
const hiddenFileInput = document.getElementById('hiddenFileInput');
const filePreviewList = document.getElementById('filePreviewList');

let fileBuffer = [];

fileInput.addEventListener('change', (event) => {
    const newFiles = Array.from(event.target.files);

    newFiles.forEach(file => {
        fileBuffer.push(file);
        const li = document.createElement('li');
        li.className = 'list-group-item d-flex justify-content-between align-items-center';
        li.textContent = file.name;

        const removeBtn = document.createElement('button');
        removeBtn.className = 'btn btn-sm btn-danger';
        removeBtn.textContent = '🗑️ Usuń';
        removeBtn.onclick = () => {
            fileBuffer = fileBuffer.filter(f => f !== file);
            filePreviewList.removeChild(li);
            syncHiddenInput();
        };

        li.appendChild(removeBtn);
        filePreviewList.appendChild(li);
    });

    syncHiddenInput();
    fileInput.value = '';
});

function syncHiddenInput() {
    const dataTransfer = new DataTransfer();
    fileBuffer.forEach(file => dataTransfer.items.add(file));
    hiddenFileInput.files = dataTransfer.files;
}