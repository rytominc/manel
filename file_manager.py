"""
File Manager - Project context and file system access
Provides Claude Code-like file awareness and project understanding
"""
import os
import asyncio
from typing import List, Dict, Any, Optional
import aiofiles
from pathlib import Path


class FileManager:
    """Manages file system access and project context"""
    
    def __init__(self):
        self.supported_extensions = {
            '.py', '.js', '.ts', '.jsx', '.tsx', '.java', '.cpp', '.c', '.h',
            '.cs', '.php', '.rb', '.go', '.rs', '.swift', '.kt', '.scala',
            '.html', '.css', '.scss', '.sass', '.vue', '.svelte',
            '.json', '.yaml', '.yml', '.toml', '.xml',
            '.md', '.txt', '.rst', '.org',
            '.sh', '.bash', '.zsh', '.fish',
            '.sql', '.graphql', '.proto'
        }
        
        self.ignore_patterns = {
            '.git', '.svn', '.hg',
            'node_modules', '__pycache__', '.pytest_cache',
            'venv', 'env', '.env',
            'dist', 'build', 'target',
            '.DS_Store', 'Thumbs.db',
            '*.pyc', '*.pyo', '*.pyd',
            '*.o', '*.so', '*.dll', '*.dylib'
        }
    
    async def get_project_context(self, project_path: str) -> str:
        """Get comprehensive project context like Claude Code does"""
        if not os.path.exists(project_path):
            return f"Project path {project_path} does not exist"
        
        context_parts = []
        
        # Project structure
        structure = await self._get_project_structure(project_path)
        context_parts.append(f"Project Structure:\n{structure}")
        
        # Key configuration files
        config_files = await self._get_config_files(project_path)
        if config_files:
            context_parts.append(f"Configuration Files:\n{config_files}")
        
        # README or documentation
        readme_content = await self._get_readme_content(project_path)
        if readme_content:
            context_parts.append(f"Project Documentation:\n{readme_content}")
        
        # Recent files (most recently modified)
        recent_files = await self._get_recent_files(project_path, limit=5)
        if recent_files:
            context_parts.append(f"Recently Modified Files:\n{recent_files}")
        
        return "\n\n".join(context_parts)
    
    async def _get_project_structure(self, project_path: str, max_depth: int = 3) -> str:
        """Get project directory structure"""
        structure_lines = []
        
        def add_directory(path: Path, prefix: str = "", depth: int = 0):
            if depth > max_depth:
                return
            
            if any(pattern in path.name for pattern in self.ignore_patterns):
                return
            
            try:
                items = sorted(path.iterdir(), key=lambda x: (x.is_file(), x.name))
                for i, item in enumerate(items):
                    is_last = i == len(items) - 1
                    current_prefix = "└── " if is_last else "├── "
                    structure_lines.append(f"{prefix}{current_prefix}{item.name}")
                    
                    if item.is_dir() and depth < max_depth:
                        extension_prefix = "    " if is_last else "│   "
                        add_directory(item, prefix + extension_prefix, depth + 1)
            except PermissionError:
                pass
        
        project_root = Path(project_path)
        structure_lines.append(project_root.name + "/")
        add_directory(project_root)
        
        return "\n".join(structure_lines[:50])  # Limit output
    
    async def _get_config_files(self, project_path: str) -> str:
        """Read important configuration files"""
        config_files = [
            'package.json', 'requirements.txt', 'Cargo.toml', 'pom.xml',
            'Dockerfile', 'docker-compose.yml', '.env.example',
            'tsconfig.json', 'pyproject.toml', 'setup.py'
        ]
        
        found_configs = []
        
        for config_file in config_files:
            config_path = os.path.join(project_path, config_file)
            if os.path.exists(config_path):
                try:
                    async with aiofiles.open(config_path, 'r', encoding='utf-8') as f:
                        content = await f.read()
                        # Limit content size
                        if len(content) > 1000:
                            content = content[:1000] + "... (truncated)"
                        found_configs.append(f"=== {config_file} ===\n{content}")
                except Exception:
                    found_configs.append(f"=== {config_file} ===\n(Unable to read file)")
        
        return "\n\n".join(found_configs)
    
    async def _get_readme_content(self, project_path: str) -> str:
        """Get README or main documentation content"""
        readme_files = ['README.md', 'README.txt', 'README.rst', 'README']
        
        for readme_file in readme_files:
            readme_path = os.path.join(project_path, readme_file)
            if os.path.exists(readme_path):
                try:
                    async with aiofiles.open(readme_path, 'r', encoding='utf-8') as f:
                        content = await f.read()
                        # Limit content for context
                        if len(content) > 2000:
                            content = content[:2000] + "... (truncated)"
                        return content
                except Exception:
                    continue
        
        return ""
    
    async def _get_recent_files(self, project_path: str, limit: int = 5) -> str:
        """Get recently modified code files with snippets"""
        recent_files = []
        
        for root, dirs, files in os.walk(project_path):
            # Skip ignored directories
            dirs[:] = [d for d in dirs if not any(pattern in d for pattern in self.ignore_patterns)]
            
            for file in files:
                file_path = os.path.join(root, file)
                file_ext = Path(file).suffix.lower()
                
                if file_ext in self.supported_extensions:
                    try:
                        stat = os.stat(file_path)
                        recent_files.append((file_path, stat.st_mtime))
                    except (OSError, IOError):
                        continue
        
        # Sort by modification time and take most recent
        recent_files.sort(key=lambda x: x[1], reverse=True)
        recent_files = recent_files[:limit]
        
        file_summaries = []
        for file_path, _ in recent_files:
            rel_path = os.path.relpath(file_path, project_path)
            try:
                async with aiofiles.open(file_path, 'r', encoding='utf-8') as f:
                    content = await f.read()
                    # Get first few lines for context
                    lines = content.split('\n')[:10]
                    preview = '\n'.join(lines)
                    if len(lines) >= 10:
                        preview += "\n... (more content)"
                    
                    file_summaries.append(f"=== {rel_path} ===\n{preview}")
            except Exception:
                file_summaries.append(f"=== {rel_path} ===\n(Unable to read file)")
        
        return "\n\n".join(file_summaries)
    
    async def read_file(self, file_path: str) -> Optional[str]:
        """Read a specific file"""
        try:
            async with aiofiles.open(file_path, 'r', encoding='utf-8') as f:
                return await f.read()
        except Exception:
            return None
    
    async def write_file(self, file_path: str, content: str) -> bool:
        """Write content to a file"""
        try:
            # Create directory if it doesn't exist
            os.makedirs(os.path.dirname(file_path), exist_ok=True)
            
            async with aiofiles.open(file_path, 'w', encoding='utf-8') as f:
                await f.write(content)
            return True
        except Exception:
            return False
    
    async def list_files(self, directory: str, pattern: Optional[str] = None) -> List[str]:
        """List files in a directory with optional pattern matching"""
        try:
            files = []
            for root, dirs, filenames in os.walk(directory):
                # Skip ignored directories
                dirs[:] = [d for d in dirs if not any(p in d for p in self.ignore_patterns)]
                
                for filename in filenames:
                    file_path = os.path.join(root, filename)
                    
                    if pattern:
                        if pattern.lower() in filename.lower():
                            files.append(file_path)
                    else:
                        files.append(file_path)
            
            return files
        except Exception:
            return []