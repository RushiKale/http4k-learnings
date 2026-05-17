import EdsCHeaderNew from '@springernature/elements/components/eds-c-header-new/js/eds-c-header-new';

if (document.readyState === 'loading') {
	document.addEventListener('DOMContentLoaded', initCode);
} else {
	initCode();
}

function initCode() {
	const header = new EdsCHeaderNew();
	header.init();
}

